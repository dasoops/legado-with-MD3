package io.legado.app.help.book

/**
 * 本地书籍书名: 去扩展名的完整文件名.
 *
 * 上游实现会从 "《书名》作者：xxx" 这类文件名中抽取简化书名, 导致同一本书的不同版本
 * 在书架显示同名、书签与 WebDAV 进度互相覆盖. 统一保留完整文件名, 让不同文件可区分.
 */
fun localBookName(fileName: String): String {
    val name = fileName.substringBeforeLast('.')
    return name.ifBlank { fileName }
}
