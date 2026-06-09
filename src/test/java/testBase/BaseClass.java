package testBase;

import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.time.Duration;
import java.util.Properties;

import org.apache.commons.lang3.RandomStringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.Platform;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.testng.annotations.Optional;

public class BaseClass {
public static WebDriver driver;
public Logger logger;
public Properties p;
	
	@BeforeClass(groups= {"Sanity", "Regression", "Master", "Datadriven"})
	@Parameters({"os", "browser"})
	
	public void setup(@Optional("windows") String os, @Optional("chrome") String br) throws IOException {
	
//	public void setup(String os, String br) throws IOException {
		FileReader file = new FileReader("./src/test/resources/config.properties");
		p = new Properties();
		p.load(file);
		
		
		logger = LogManager.getLogger(this.getClass());		//log4j2
		
		if(p.getProperty("execution_env").equalsIgnoreCase("remote"))
		{
		    DesiredCapabilities capabilities = new DesiredCapabilities();

		    // os
		    if(os.equalsIgnoreCase("windows"))
		    {
		        capabilities.setPlatform(Platform.WIN10);
		    }
		    else if(os.equalsIgnoreCase("mac"))
		    {
		        capabilities.setPlatform(Platform.WIN10);
		    }
		    else
		    {
		        System.out.println("No matching os");
		        return;
		    }
		     
		    //browser
		    switch(br.toLowerCase())
		    {
		    case "chrome": capabilities.setBrowserName("chrome"); break;
		    case "edge": capabilities.setBrowserName("MicrosoftEdge"); break;
		    default: System.out.println("No maching browser"); return;
		    }
		    
//		    driver= new RemoteWebDriver(new URL("http://localhost:4444/WD/hub"),capabilities);
		    driver = new RemoteWebDriver(new URL("http://localhost:4444"), capabilities);
		}
		
		if(p.getProperty("execution_env").equalsIgnoreCase("local"))
		{
			switch(br.toLowerCase())
			{
			    case "chrome":
			        driver = new ChromeDriver();
			        break;

			    case "edge":
			        driver = new EdgeDriver();
			        break;

			    case "firefox":
			        driver = new FirefoxDriver();
			        break;

			    default:
			        System.out.println("Invalid browser name..");
			        return;
			}
		}
		
		
		driver.manage().deleteAllCookies();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
		driver.get(p.getProperty("appURL1"));
		driver.manage().window().maximize();
	}
	
	@AfterClass
	public void tearDown() {
		driver.quit();
	}
	
	public String randomString() {

	    String generatedString = RandomStringUtils.randomAlphabetic(5);
	    return generatedString;
	}
	
	public String randomNumber() {

	    String generatedNumber = RandomStringUtils.randomNumeric(10);
	    return generatedNumber;
	}
	
	public String randomAlphaNumeric() {
		String generatedString = RandomStringUtils.randomAlphabetic(5);
	    String generatedNumber = RandomStringUtils.randomNumeric(5);
	    return (generatedString + "@" +generatedNumber);
	}
	
	public String captureScreen(String tname) throws IOException {

	    String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(new Date());

	    TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
	    File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);

	    String targetFilePath = System.getProperty("user.dir") + "\\screenshots\\" 
	                            + tname + "_" + timeStamp + ".png";

	    File targetFile = new File(targetFilePath);

	    sourceFile.renameTo(targetFile);

	    return targetFilePath;
	}
}
