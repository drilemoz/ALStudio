package alsistemas.alstudio

import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class ProjectMediaSpaceTest {
    @Test fun reserveAndUnknownSize() {
        val reserve = ProjectMediaSpace.RESERVE_BYTES
        assertTrue(ProjectMediaSpace.canCopy(100, reserve + 100))
        assertFalse(ProjectMediaSpace.canCopy(101, reserve + 100))
        assertFalse(ProjectMediaSpace.canCopy(-1, reserve - 1))
        assertTrue(ProjectMediaSpace.canCopy(-1, reserve))
        assertFalse(ProjectMediaSpace.canCopy(Long.MAX_VALUE, reserve))
    }
}
