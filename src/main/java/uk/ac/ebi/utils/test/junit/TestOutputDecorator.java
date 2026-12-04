package uk.ac.ebi.utils.test.junit;

import java.text.MessageFormat;

import org.apache.commons.lang3.StringUtils;
import org.junit.Rule;
import org.junit.rules.ExternalResource;
import org.junit.rules.TestRule;
import org.junit.runner.Description;
import org.junit.runner.notification.RunListener;
import org.junit.runners.model.Statement;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

/**
 * # An output decorator for JUnit
 *
 * Logs a nice header with the test name before the test and a similar trailer 
 * afterward.  
 * 
 * This can be used in two ways. One is as a {@link TestRule}, pretty much the same way you would use 
 * {@link ExternalResource}. Another option is to add this listener to your runner of choice in order to be invoked 
 * automatically for all the tests run via that runner.  
 * 
 * For instance, see
 * [here](http://maven.apache.org/plugins/maven-surefire-plugin/examples/junit.html#Using_custom_listeners_and_reporters)
 * for what concerns Maven/Surefire. The JUtils's POM is itself another example of that.  
 * 
 * **WARNING**: this uses Log4j, you need to enable the INFO level to see anything.  
 * 
 * <dl><dt>date</dt><dd>Jan 27, 2012</dd></dl>
 * @author brandizi
 *
 */
public class TestOutputDecorator extends RunListener implements TestRule 
{
	private Logger log = LogManager.getLogger ( this.getClass () );
	
	/**
	 * Common head/trail log reporter.
	 */
	private void decorateTestOutput ( String logFormat, Description testDescriptor  )
	{
		String msg = MessageFormat.format ( logFormat, testDescriptor.getDisplayName () );
		log.info ( "     " + StringUtils.center ( msg, 110, "=-" ) );
	}
	
	@Override
	public void testStarted ( Description description ) throws Exception
	{
		decorateTestOutput ( " {0} ", description );
	}

	@Override
	public void testFinished ( Description description ) throws Exception
	{
		decorateTestOutput ( " /end: {0} ", description );
	}

	/**
	 * You can use this class either as a listener, or a {@link Rule}, so we have this method too, to be called by
	 * JUnit in the second case.
	 */
	@Override
	public Statement apply ( final Statement base, final Description description )
	{
		return new Statement() {
			@Override
			public void evaluate() throws Throwable {
				testStarted ( description );
				try {
					base.evaluate();
				} finally {
					testFinished ( description );
				}
			}
		};	
	}

}
