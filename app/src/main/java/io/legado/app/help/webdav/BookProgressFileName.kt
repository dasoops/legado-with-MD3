package io.legado.app.help.webdav

import io.legado.app.data.entities.Book
import io.legado.app.help.book.localBookName
import io.legado.app.utils.UrlUtil
import io.legado.app.utils.normalizeFileName

/**
 * WebDAV 阅读进度文件名.
 *
 * 新文件名基于原始文件名 (originName), 不再使用可编辑的 name/author:
 * - 同名不同版本的书 (如不同校对版) 不会互相覆盖进度;
 * - 用户手动改名不会改变同步 key, 跨端仍可匹配;
 * - 同一文件在不同设备上只要文件名一致, 路径不同也能同步.
 */
object BookProgressFileName {
    fun currentName(book: Book): String {
        val source = if (book.originName.isNotBlank()) localBookName(book.originName) else book.name
        return build(source)
    }

    /** 旧版本按 "书名_作者" 生成的 key, 仅用于读取升级前已上传的进度 */
    fun legacyName(book: Book): String = build("${book.name}_${book.author}")

    private fun build(source: String): String = UrlUtil.replaceReservedChar(source.normalizeFileName()) + ".json"
}
