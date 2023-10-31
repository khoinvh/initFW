import com.basefw.tests.AbstractWebDriverTestCase;
import com.basefw.ulti.BaseLog;
import org.testng.annotations.Test;

import java.text.SimpleDateFormat;
import java.util.Date;

public class test{
    @Test
    public static void test1() throws InterruptedException {
        BaseLog.info("Happy testing1111111111111111111");
        Thread.sleep(5000);
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
        String formattedDate = dateFormat.format(date);
        BaseLog.info("date1" +formattedDate);

    }

    @Test
    public static void test2() throws InterruptedException {
        BaseLog.info("Happy testing11212121212");
        Thread.sleep(2000);
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
        String formattedDate = dateFormat.format(date);
        BaseLog.info("Date2"+formattedDate);
    }
}
