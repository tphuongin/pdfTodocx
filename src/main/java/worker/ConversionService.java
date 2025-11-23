package worker;

import model.bean.ConversionTask;
import model.bean.TaskStatus;
import model.dao.ConvertDAO;

// >>> THƯ VIỆN CẦN THIẾT CHO GIẢI PHÁP ỔN ĐỊNH <<<
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
// <<<

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path; 
import java.nio.file.Paths;
import java.sql.SQLException;
// THAY THẾ FileInputStream bằng Files.readAllBytes
import java.nio.file.Files;
import java.io.ByteArrayInputStream; // Dùng để tải từ byte[]
import java.io.InputStream;
import java.io.FileInputStream; 
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 * Service chứa logic nghiệp vụ chuyển đổi file PDF sang DOCX.
 * SỬ DỤNG PHƯƠNG PHÁP ỔN ĐỊNH: Trích xuất văn bản bằng PDFBox và ghi DOCX bằng POI.
 */
public class ConversionService {

    private final ConvertDAO convertDAO = new ConvertDAO();

    // Loại bỏ mọi tham chiếu đến LibreOffice/JODConverter
    private static final Object DUMMY_MANAGER = new Object();

    private final String UPLOAD_DIRECTORY_ROOT = "D:/pdf_converter_uploads/";

    // --- CÁC PHƯƠNG THỨC TĨNH JODConverter (GIẢ LẬP) ---
    public static void stopOfficeManager() {
        System.out.println("WORKER: JODConverter DUMMY mode. Stopping DUMMY Office Manager.");
    }
    // ----------------------------------------------------


    public boolean processTask(ConversionTask task) {
        String pdfFilePath = task.getPdfFilePath();
        String docxFilePath = null;
        String status = TaskStatus.FAILED.name();

        System.out.println("WORKER: Starting process for Task ID: " + task.getId() + ", File: " + pdfFilePath);
        System.out.println("WORKER: Conversion Mode: Apache PDFBox (Text Extraction)");

        try {
            // 1. Xác định đường dẫn input/output
            Path inputPath = Paths.get(UPLOAD_DIRECTORY_ROOT, pdfFilePath);
            Path parentDir = inputPath.getParent();

            String fileNameWithoutExt = task.getOriginalName().substring(0, task.getOriginalName().lastIndexOf('.'));
            String outputFileName = fileNameWithoutExt + "_" + task.getId() + ".docx";

            Path docxOutputPath = parentDir.resolve(outputFileName);
            
            docxFilePath = Paths.get(pdfFilePath).getParent().resolve(outputFileName).toString();

            // 2. Thực hiện chuyển đổi PDF sang DOCX (PDFBox + POI)
            // Đã sửa đổi để truyền inputPath
            boolean conversionSuccess = convertPdfToDocx(docxOutputPath.toFile(), inputPath, task);

            // 3. Cập nhật trạng thái Task
            if (conversionSuccess) {
                status = TaskStatus.FINISHED.name();
                System.out.println("WORKER: Task ID: " + task.getId() + " finished. Output: " + docxFilePath);
            } else {
                System.err.println("WORKER: Task ID: " + task.getId() + " FAILED during conversion.");
            }

            convertDAO.updateTaskStatus(task.getId(), status, docxFilePath);
            return conversionSuccess;

        } catch (Exception e) {
            System.err.println("WORKER ERROR: Fatal error during task " + task.getId() + ": " + e.getMessage());
            e.printStackTrace();
            try {
                convertDAO.updateTaskStatus(task.getId(), TaskStatus.FAILED.name(), docxFilePath);
            } catch (SQLException ex) {
                System.err.println("WORKER ERROR: Failed to update status to FAILED for task " + task.getId());
            }
            return false;
        }
    }


    /**
     * Trích xuất văn bản từ PDF (dùng PDFBox) và ghi vào DOCX (dùng POI).
     * @param docxOutputFile File DOCX đầu ra.
     * @param pdfInputPath Đường dẫn đến file PDF (dùng để đọc bytes).
     * @param task Thông tin nhiệm vụ.
     */
    private boolean convertPdfToDocx(File docxOutputFile, Path pdfInputPath, ConversionTask task) {
        PDDocument pdfDocument = null;
        System.out.println("WORKER: Starting PDFBox conversion...");
        try {
            // 1. Tạo thư mục nếu chưa có
            docxOutputFile.getParentFile().mkdirs();

            // 2. Đọc toàn bộ file PDF vào Byte Array (Giải pháp tương thích phổ quát)
            byte[] pdfBytes = Files.readAllBytes(pdfInputPath);
            
            // 2b. Tải PDDocument từ InputStream (Giải pháp phổ quát và ổn định nhất)
            // LỖI BIÊN DỊCH ĐƯỢC GIẢI QUYẾT TẠI ĐÂY BẰNG CÁCH DÙNG Stream
            try (InputStream is = new ByteArrayInputStream(pdfBytes)) {
                pdfDocument = PDDocument.load(is); // <<< SỬ DỤNG LOAD(InputStream) >>>
            }
            
            PDFTextStripper stripper = new PDFTextStripper();
            String pdfText = stripper.getText(pdfDocument);
            
            System.out.println("WORKER: PDF text extracted successfully. Length: " + pdfText.length());

            // 3. Ghi văn bản vào file DOCX bằng Apache POI
            try (FileOutputStream out = new FileOutputStream(docxOutputFile);
                 XWPFDocument document = new XWPFDocument()) {

                XWPFParagraph paragraph = document.createParagraph();
                XWPFRun run = paragraph.createRun();
                
                // Ghi toàn bộ văn bản trích xuất (Định dạng đơn giản, mất layout)
                run.setText(pdfText); 
                
                document.write(out);
            }
            
            // Giả lập thời gian xử lý
            Thread.sleep(500); 
            return true;

        } catch (Exception e) {
            System.err.println("FALLBACK CONVERSION ERROR: Failed to convert PDF to DOCX using PDFBox/POI.");
            e.printStackTrace();
            return false;
        } finally {
            // Đảm bảo đóng tài liệu PDF
            if (pdfDocument != null) {
                try {
                    pdfDocument.close();
                } catch (IOException e) {
                    Logger.getLogger(ConversionService.class.getName()).log(Level.SEVERE, "Failed to close PDF document.", e);
                }
            }
        }
    }
}