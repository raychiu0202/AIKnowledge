package cn.iocoder.aios.module.search.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 文本提取服务 — 从文件字节流中提取纯文本
 * 支持：txt、pdf、doc、docx、xls、xlsx、ppt、pptx
 */
@Service
@Slf4j
public class TextExtractService {

    /** 最大提取字符数，防止超大文件撑爆 ES */
    private static final int MAX_TEXT_LENGTH = 50000;

    /**
     * 从文件内容中提取纯文本
     *
     * @param fileContent 文件字节流
     * @param fileType    文件类型（txt/pdf/doc/docx 等）
     * @return 提取的纯文本，失败返回空字符串
     */
    public String extractText(byte[] fileContent, String fileType) {
        if (fileContent == null || fileContent.length == 0) {
            return "";
        }
        try {
            String text;
            if (fileType == null) {
                text = new String(fileContent, StandardCharsets.UTF_8);
            } else {
                switch (fileType.toLowerCase()) {
                    case "pdf":
                        text = extractPdf(fileContent);
                        break;
                    case "doc":
                        text = extractDoc(fileContent);
                        break;
                    case "docx":
                        text = extractDocx(fileContent);
                        break;
                    case "xls":
                    case "xlsx":
                        text = extractExcel(fileContent);
                        break;
                    case "ppt":
                    case "pptx":
                        // ppt/pptx 暂不支持文本提取，返回空
                        return "";
                    // 以下格式不支持文本提取
                    case "jpg": case "jpeg": case "png": case "gif":
                    case "bmp": case "webp": case "svg": case "ico":
                    case "mp3": case "wav": case "ogg": case "flac":
                    case "mp4": case "webm": case "avi": case "mov":
                    case "zip": case "rar": case "7z":
                        return "";
                    case "txt":
                    case "md":
                    case "csv":
                    case "json":
                    case "xml":
                    case "html":
                    case "htm":
                    case "log":
                    default:
                        text = new String(fileContent, StandardCharsets.UTF_8);
                        break;
                }
            }
            // 截断并清理
            if (text.length() > MAX_TEXT_LENGTH) {
                text = text.substring(0, MAX_TEXT_LENGTH);
            }
            return text.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", " ").trim();
        } catch (Exception e) {
            log.warn("文本提取失败, fileType={}: {}", fileType, e.getMessage());
            return "";
        }
    }

    private String extractPdf(byte[] fileContent) throws IOException {
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(fileContent))) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String extractDoc(byte[] fileContent) throws IOException {
        try (WordExtractor extractor = new WordExtractor(new ByteArrayInputStream(fileContent))) {
            return extractor.getText();
        }
    }

    private String extractDocx(byte[] fileContent) throws IOException {
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(fileContent))) {
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            StringBuilder sb = new StringBuilder();
            for (XWPFParagraph para : paragraphs) {
                String text = para.getText();
                if (text != null && !text.isEmpty()) {
                    sb.append(text).append("\n");
                }
            }
            return sb.toString();
        }
    }

    private String extractExcel(byte[] fileContent) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(fileContent))) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                sb.append("=== ").append(sheet.getSheetName()).append(" ===\n");
                for (Row row : sheet) {
                    StringBuilder rowText = new StringBuilder();
                    for (Cell cell : row) {
                        String cellValue = getCellValue(cell);
                        if (!cellValue.isEmpty()) {
                            if (rowText.length() > 0) rowText.append("\t");
                            rowText.append(cellValue);
                        }
                    }
                    if (rowText.length() > 0) {
                        sb.append(rowText).append("\n");
                    }
                }
            }
            return sb.toString();
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try { return cell.getStringCellValue(); }
                catch (Exception e) { return String.valueOf(cell.getNumericCellValue()); }
            default:
                return "";
        }
    }
}
