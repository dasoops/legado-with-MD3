package io.legado.app.help.book

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalBookNamingTest {
    @Test
    fun `保留完整文件名作为书名`() {
        assertEquals(
            "《娱乐春秋》（校对版全本）作者：姬叉",
            localBookName("《娱乐春秋》（校对版全本）作者：姬叉.txt"),
        )
    }

    @Test
    fun `只去掉最后一个扩展名`() {
        assertEquals("book.v1.2", localBookName("book.v1.2.txt"))
    }

    @Test
    fun `裸文件名带作者时不再拆分`() {
        assertEquals("娱乐春秋 作者：姬叉", localBookName("娱乐春秋 作者：姬叉.txt"))
    }

    @Test
    fun `无扩展名时保留原名`() {
        assertEquals("娱乐春秋", localBookName("娱乐春秋"))
    }

    @Test
    fun `只有扩展名时不返回空书名`() {
        assertEquals(".txt", localBookName(".txt"))
    }
}
