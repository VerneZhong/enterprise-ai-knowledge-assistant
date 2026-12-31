package com.verne.knowledge.parser;

import java.io.InputStream;

/**
 * DocumentParser 解析インターフェースを定義し、多様なドキュメント形式の解析をサポートする。
 *
 * @author Verne
 * @since 2026-12-28
 */
public interface DocumentParser {
    /**
     * 解析ドキュメントファイル、解析結果を返す。
     *
     * @param inputStream ドキュメント入力ストリーム
     * @param fileName ドキュメントファイル名
     * @return 解析結果
     */
    ParsedDocument parse(InputStream inputStream, String fileName);
}
