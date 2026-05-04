package cn.iocoder.aios.module.search.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 文档分块服务
 * <p>
 * 按字符数将文档文本切分为重叠的分块，优先在句号、换行等自然边界处断开。
 * 默认：800字符/块，50字符重叠。
 */
@Service
@Slf4j
public class DocumentChunker {

    private static final int CHUNK_SIZE = 800;
    private static final int OVERLAP_SIZE = 50;
    private static final int MIN_CHUNK_SIZE = 50;

    /**
     * 将文本切分为分块
     */
    public List<String> chunk(String text) {
        List<ChunkInfo> infos = chunkWithIndex(text);
        List<String> result = new ArrayList<>(infos.size());
        for (ChunkInfo info : infos) {
            result.add(info.getContent());
        }
        return result;
    }

    /**
     * 将文本切分为带序号的分块
     */
    public List<ChunkInfo> chunkWithIndex(String text) {
        List<ChunkInfo> chunks = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return chunks;
        }

        // 清理文本
        text = text.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", " ").trim();
        if (text.length() <= CHUNK_SIZE) {
            chunks.add(new ChunkInfo(0, text));
            return chunks;
        }

        int index = 0;
        int start = 0;

        while (start < text.length()) {
            int end = Math.min(start + CHUNK_SIZE, text.length());

            // 非最后一块时，尝试在自然边界处断开
            if (end < text.length()) {
                int boundary = findNaturalBoundary(text, start + CHUNK_SIZE / 2, end);
                if (boundary > start + MIN_CHUNK_SIZE) {
                    end = boundary;
                }
            }

            String chunkText = text.substring(start, end).trim();
            if (!chunkText.isEmpty()) {
                chunks.add(new ChunkInfo(index++, chunkText));
            }

            // 下一块起点：当前位置 - 重叠
            start = end - OVERLAP_SIZE;
            if (start <= end - MIN_CHUNK_SIZE) {
                // 正常重叠
            } else {
                start = end; // 避免无限循环
            }
        }

        return chunks;
    }

    /**
     * 在 [searchStart, searchEnd] 范围内查找自然断点（句号、换行等）
     */
    private int findNaturalBoundary(String text, int searchStart, int searchEnd) {
        // 从 searchEnd 往前找自然边界
        for (int i = searchEnd; i > searchStart; i--) {
            char c = text.charAt(i);
            if (c == '。' || c == '\n' || c == '！' || c == '？' || c == '.' || c == '!' || c == '?') {
                return i + 1; // 断点在标点之后
            }
        }
        return searchEnd; // 没找到自然边界，直接截断
    }

    @Data
    @AllArgsConstructor
    public static class ChunkInfo {
        private int index;
        private String content;
    }

}
