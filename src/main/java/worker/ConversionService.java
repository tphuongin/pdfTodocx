	package worker;
	
	import model.bean.ConversionTask;
	import model.bean.TaskStatus;
	import model.dao.ConvertDAO;
	
	import org.apache.pdfbox.pdmodel.PDDocument;
	import org.apache.pdfbox.text.PDFTextStripper;
	import org.apache.pdfbox.text.TextPosition;
	import org.apache.poi.xwpf.usermodel.*;
	import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTShd;
	import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTP;
	import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTR;
	import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTText;
	
	import java.io.File;
	import java.io.FileOutputStream;
	import java.io.IOException;
	import java.nio.file.Path; 
	import java.nio.file.Paths;
	import java.sql.SQLException;
	import java.io.InputStream;
	import java.io.FileInputStream; 
	import java.util.logging.Level;
	import java.util.logging.Logger;
	import java.util.ArrayList;
	import java.util.List;
	
	/**
	 * Service chuyển đổi PDF sang DOCX với cố gắng bảo toàn layout
	 */
	public class ConversionService {
	
	    private final ConvertDAO convertDAO = new ConvertDAO();
	    private final String UPLOAD_DIRECTORY_ROOT = "D:/pdf_converter_uploads/";
	
	    public static void stopOfficeManager() {
	        System.out.println("WORKER: JODConverter DUMMY mode. Stopping DUMMY Office Manager.");
	    }
	
	    public boolean processTask(ConversionTask task) {
	        String pdfFilePath = task.getPdfFilePath();
	        String docxFilePath = null;
	        String status = TaskStatus.FAILED.name();
	
	        System.out.println("WORKER: Starting process for Task ID: " + task.getId() + ", File: " + pdfFilePath);
	        System.out.println("WORKER: Conversion Mode: PDFBox with Layout Preservation");
	
	        try {
	            Path inputPath = Paths.get(UPLOAD_DIRECTORY_ROOT, pdfFilePath);
	            Path parentDir = inputPath.getParent();
	
	            String fileNameWithoutExt = task.getOriginalName().substring(0, task.getOriginalName().lastIndexOf('.'));
	            String outputFileName = fileNameWithoutExt + "_" + task.getId() + ".docx";
	
	            Path docxOutputPath = parentDir.resolve(outputFileName);
	            docxFilePath = Paths.get(pdfFilePath).getParent().resolve(outputFileName).toString();
	
	            boolean conversionSuccess = convertPdfToDocxPreserveLayout(inputPath, docxOutputPath, task);
	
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
	     * Chuyển đổi PDF sang DOCX với cố gắng bảo toàn layout
	     */
	    private boolean convertPdfToDocxPreserveLayout(Path pdfInputPath, Path docxOutputPath, ConversionTask task) {
	        PDDocument pdfDocument = null;
	        System.out.println("WORKER: Starting PDF conversion with layout preservation...");
	        
	        try {
	            docxOutputPath.getParent().toFile().mkdirs();
	
	            File pdfFile = pdfInputPath.toFile();
	            if (!pdfFile.exists() || !pdfFile.canRead()) {
	                System.err.println("WORKER ERROR: PDF file not found or cannot be read: " + pdfInputPath);
	                return false;
	            }
	
	            // Sử dụng PDFTextStripper tùy chỉnh để lấy thông tin vị trí
	            pdfDocument = PDDocument.load(pdfFile);
	            
	            LayoutPreservingTextStripper stripper = new LayoutPreservingTextStripper();
	            stripper.setSortByPosition(true); // Quan trọng: sắp xếp theo vị trí
	            String pdfText = stripper.getText(pdfDocument);
	            
	            List<TextLine> textLines = stripper.getTextLines();
	            
	            System.out.println("WORKER: Extracted " + textLines.size() + " text lines with position data");
	
	            // Tạo DOCX với thông tin vị trí
	            return createDocumentWithLayout(docxOutputPath, textLines, task);
	
	        } catch (Exception e) {
	            System.err.println("LAYOUT PRESERVATION ERROR: " + e.getMessage());
	            e.printStackTrace();
	            return false;
	        } finally {
	            if (pdfDocument != null) {
	                try {
	                    pdfDocument.close();
	                } catch (IOException e) {
	                    Logger.getLogger(ConversionService.class.getName()).log(Level.SEVERE, "Failed to close PDF document.", e);
	                }
	            }
	        }
	    }
	
	    /**
	     * Tạo document DOCX với thông tin layout
	     */
	    private boolean createDocumentWithLayout(Path docxOutputPath, List<TextLine> textLines, ConversionTask task) {
	        try (XWPFDocument document = new XWPFDocument();
	             FileOutputStream out = new FileOutputStream(docxOutputPath.toFile())) {
	            
	            // Nhóm các dòng thành paragraphs dựa trên vị trí Y
	            List<TextParagraph> paragraphs = groupLinesIntoParagraphs(textLines);
	            
	            System.out.println("WORKER: Grouped into " + paragraphs.size() + " paragraphs");
	            
	            for (TextParagraph paragraph : paragraphs) {
	                createParagraphFromLines(document, paragraph);
	            }
	            
	            document.write(out);
	            System.out.println("WORKER: DOCX created successfully with layout preservation");
	            return true;
	            
	        } catch (Exception e) {
	            System.err.println("WORKER: Error creating DOCX with layout: " + e.getMessage());
	            e.printStackTrace();
	            return false;
	        }
	    }
	
	    /**
	     * Nhóm các dòng thành paragraphs dựa trên vị trí Y
	     */
	    private List<TextParagraph> groupLinesIntoParagraphs(List<TextLine> textLines) {
	        List<TextParagraph> paragraphs = new ArrayList<>();
	        if (textLines.isEmpty()) return paragraphs;
	        
	        TextParagraph currentParagraph = new TextParagraph();
	        currentParagraph.addLine(textLines.get(0));
	        
	        for (int i = 1; i < textLines.size(); i++) {
	            TextLine currentLine = textLines.get(i);
	            TextLine previousLine = textLines.get(i - 1);
	            
	            // Tính khoảng cách Y giữa các dòng
	            float lineSpacing = Math.abs(currentLine.getY() - previousLine.getY());
	            
	            // Nếu khoảng cách lớn hơn ngưỡng, tạo paragraph mới
	            if (lineSpacing > 20) { // Ngưỡng có thể điều chỉnh
	                paragraphs.add(currentParagraph);
	                currentParagraph = new TextParagraph();
	            }
	            
	            currentParagraph.addLine(currentLine);
	        }
	        
	        paragraphs.add(currentParagraph);
	        return paragraphs;
	    }
	
	    /**
	     * Tạo paragraph DOCX từ các dòng đã nhóm
	     */
	    private void createParagraphFromLines(XWPFDocument document, TextParagraph paragraph) {
	        XWPFParagraph docxParagraph = document.createParagraph();
	        
	        // Cấu hình paragraph
	        docxParagraph.setSpacingAfter(100);
	        
	        // Thêm các dòng vào paragraph
	        for (TextLine line : paragraph.getLines()) {
	            XWPFRun run = docxParagraph.createRun();
	            run.setText(line.getText());
	            run.setFontFamily("Times New Roman");
	            run.setFontSize(10);
	            
	            // Thêm ngắt dòng nếu không phải dòng cuối
	            if (paragraph.getLines().indexOf(line) < paragraph.getLines().size() - 1) {
	                run.addBreak();
	            }
	        }
	        
	        // Áp dụng định dạng thông minh dựa trên nội dung
	        applySmartFormatting(docxParagraph, paragraph);
	    }
	
	    /**
	     * Áp dụng định dạng thông minh cho paragraph
	     */
	    private void applySmartFormatting(XWPFParagraph paragraph, TextParagraph textParagraph) {
	        String fullText = textParagraph.getFullText();
	        
	        // Kiểm tra và áp dụng các định dạng đặc biệt
	        if (isCentered(textParagraph)) {
	            paragraph.setAlignment(ParagraphAlignment.CENTER);
	        } else if (isRightAligned(textParagraph)) {
	            paragraph.setAlignment(ParagraphAlignment.RIGHT);
	        } else {
	            paragraph.setAlignment(ParagraphAlignment.LEFT);
	        }
	        
	        // Định dạng tiêu đề
	        if (isHeading(fullText)) {
	            for (XWPFRun run : paragraph.getRuns()) {
	                run.setBold(true);
	                run.setFontSize(14);
	            }
	            paragraph.setSpacingAfter(200);
	        }
	        
	        // Định dạng danh sách
	        if (isListItem(fullText)) {
	            paragraph.setIndentationLeft(200);
	            for (XWPFRun run : paragraph.getRuns()) {
	                if (run.getText(0) != null && run.getText(0).matches("^[•▪➢➤⦿⚬○◘◙◦\\-*]\\s+.*")) {
	                    run.setBold(true);
	                }
	            }
	        }
	    }
	
	    /**
	     * Kiểm tra xem paragraph có được căn giữa không
	     */
	    private boolean isCentered(TextParagraph paragraph) {
	        // Logic đơn giản: nếu hầu hết các dòng có X gần với trung tâm
	        float avgX = paragraph.getAverageX();
	        return avgX > 200 && avgX < 300; // Giả sử trang rộng ~600
	    }
	
	    /**
	     * Kiểm tra xem paragraph có được căn phải không
	     */
	    private boolean isRightAligned(TextParagraph paragraph) {
	        float avgX = paragraph.getAverageX();
	        return avgX > 400; // Giả sử trang rộng ~600
	    }
	
	    /**
	     * Kiểm tra có phải tiêu đề không
	     */
	    private boolean isHeading(String text) {
	        if (text.length() > 150) return false;
	        
	        String[] headingIndicators = {
	            "chương", "phần", "mục", "bài", "I.", "II.", "III.", "IV.", "V.", 
	            "1.", "2.", "3.", "4.", "5.", "A.", "B.", "C.", "D.", "E.",
	            "CHAPTER", "SECTION", "PART", "MỤC LỤC", "TÀI LIỆU THAM KHẢO"
	        };
	        
	        String lowerText = text.toLowerCase();
	        for (String indicator : headingIndicators) {
	            if (lowerText.startsWith(indicator.toLowerCase()) || 
	                lowerText.contains(indicator.toLowerCase())) {
	                return true;
	            }
	        }
	        
	        return text.length() < 100 && Character.isUpperCase(text.charAt(0));
	    }
	
	    /**
	     * Kiểm tra có phải mục danh sách không
	     */
	    private boolean isListItem(String text) {
	        return text.matches("^[•▪➢➤⦿⚬○◘◙◦\\-*]\\s+.*") ||
	               text.matches("^o\\s+.*") ||
	               text.matches("^\\d+\\.\\s+.*") ||
	               text.matches("^\\[\\d+\\]\\s+.*") ||
	               text.matches("^[a-zA-Z]\\)\\s+.*");
	    }
	
	    /**
	     * PDFTextStripper tùy chỉnh để lấy thông tin vị trí
	     */
	    private static class LayoutPreservingTextStripper extends PDFTextStripper {
	        private List<TextLine> textLines = new ArrayList<>();
	        
	        public LayoutPreservingTextStripper() throws IOException {
	            super();
	        }
	        
	        @Override
	        protected void writeString(String string, List<TextPosition> textPositions) throws IOException {
	            if (string.trim().isEmpty()) return;
	            
	            // Lấy thông tin vị trí từ textPositions
	            float x = textPositions.get(0).getXDirAdj();
	            float y = textPositions.get(0).getYDirAdj();
	            
	            textLines.add(new TextLine(string.trim(), x, y));
	            super.writeString(string, textPositions);
	        }
	        
	        public List<TextLine> getTextLines() {
	            return textLines;
	        }
	    }
	
	    /**
	     * Lớp đại diện cho một dòng văn bản với vị trí
	     */
	    private static class TextLine {
	        private String text;
	        private float x;
	        private float y;
	        
	        public TextLine(String text, float x, float y) {
	            this.text = text;
	            this.x = x;
	            this.y = y;
	        }
	        
	        public String getText() { return text; }
	        public float getX() { return x; }
	        public float getY() { return y; }
	    }
	
	    /**
	     * Lớp đại diện cho một paragraph (nhóm các dòng liên quan)
	     */
	    private static class TextParagraph {
	        private List<TextLine> lines = new ArrayList<>();
	        
	        public void addLine(TextLine line) {
	            lines.add(line);
	        }
	        
	        public List<TextLine> getLines() {
	            return lines;
	        }
	        
	        public String getFullText() {
	            StringBuilder sb = new StringBuilder();
	            for (TextLine line : lines) {
	                if (sb.length() > 0) sb.append(" ");
	                sb.append(line.getText());
	            }
	            return sb.toString();
	        }
	        
	        public float getAverageX() {
	            if (lines.isEmpty()) return 0;
	            float sum = 0;
	            for (TextLine line : lines) {
	                sum += line.getX();
	            }
	            return sum / lines.size();
	        }
	    }
	}