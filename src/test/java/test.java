import com.basefw.ulti.BaseLog;
import org.testng.annotations.Test;

public class test {
    @Test
    public static void test(){
        BaseLog.info("Happy testing");
        BaseLog.step("1. Go to Google.com");
        BaseLog.check("1. Go to Google.com");
        BaseLog.debug("1. Go to Google.com");
        BaseLog.action("1. Go to Google.com");
        BaseLog.warn("1. Go to Google.com");

    }
}
