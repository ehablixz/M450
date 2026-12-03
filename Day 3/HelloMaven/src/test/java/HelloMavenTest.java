import org.junit.Assert;
import org.junit.Test;

public class HelloMavenTest {
    @Test
    public void helloMavenTest() {
        Assert.assertEquals("Hello Maven!", HelloMaven.helloMaven());
    }
}