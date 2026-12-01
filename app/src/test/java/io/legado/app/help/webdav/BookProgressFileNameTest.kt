package io.legado.app.help.webdav

import io.legado.app.data.entities.Book
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class BookProgressFileNameTest {
    @Test
    fun `新文件名基于原始文件名, 旧文件名保留兼容`() {
        val book =
            Book(
                bookUrl = "/Books/《娱乐春秋》（校对版全本）作者：姬叉.txt",
                originName = "《娱乐春秋》（校对版全本）作者：姬叉.txt",
                name = "娱乐春秋",
                author = "姬叉",
            )

        assertEquals(
            "《娱乐春秋》（校对版全本）作者：姬叉.json",
            BookProgressFileName.currentName(book),
        )
        assertEquals("娱乐春秋_姬叉.json", BookProgressFileName.legacyName(book))
        assertNotEquals(
            BookProgressFileName.currentName(book),
            BookProgressFileName.legacyName(book),
        )
    }

    @Test
    fun `不同校对版生成不同进度文件名`() {
        val first = Book(originName = "《娱乐春秋》（校对版全本）作者：姬叉.txt", name = "娱乐春秋", author = "姬叉")
        val second = Book(originName = "《娱乐春秋》（精校版）作者：姬叉.txt", name = "娱乐春秋", author = "姬叉")

        assertEquals(
            BookProgressFileName.legacyName(first),
            BookProgressFileName.legacyName(second),
        )
        assertNotEquals(
            BookProgressFileName.currentName(first),
            BookProgressFileName.currentName(second),
        )
    }

    @Test
    fun `缺少原始文件名时回退到书名`() {
        val book = Book(originName = "", name = "娱乐春秋", author = "姬叉")

        assertEquals("娱乐春秋.json", BookProgressFileName.currentName(book))
    }

    @Test
    fun `替换文件系统保留字符`() {
        val book = Book(originName = "a/b:c*d?.txt")

        assertEquals("a_b_c_d_.json", BookProgressFileName.currentName(book))
    }
}
