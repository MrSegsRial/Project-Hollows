package hollow.client.vfx;

import org.junit.Test;
import static org.junit.Assert.*;

public class CursorTest {
    @Test public void repeatedFramesGapsAndRestarts(){
        JudgeVfx.Cursor c=new JudgeVfx.Cursor();
        assertEquals(32,c.advance("combo",33));
        assertEquals(33,c.advance("combo",33));
        assertEquals(33,c.advance("combo",36));
        assertEquals(36,c.advance("combo",36));
        assertEquals(-1,c.advance("combo",0));
        assertEquals(5,c.advance("recovery",6));
    }
}
