package uk.ac.ebi.utils.opt.test.junit;

import java.lang.reflect.Method;
import java.text.MessageFormat;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.TestSource;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;

/**
 * # An output decorator for JUnit
 *
 * Logs a nice header with the test name before the test and a similar trailer
 * afterward.
 *
 * This can be used in two ways:
 *
 * * As a JUnit Platform {@link TestExecutionListener}, which is invoked automatically for all the tests run
 *   by the launcher it's registered with. With Maven, the simplest way to do that is via the Surefire's
 *   `listener` property (supported for the JUnit Platform since Surefire 3.6.1), see
 *   [here](https://maven.apache.org/surefire/maven-surefire-plugin/examples/junit-platform.html). The
 *   JUtils's POM is itself an example of that.
 *   As an alternative, you can register it via the Java service loader mechanism, by adding a file named
 *   `META-INF/services/org.junit.platform.launcher.TestExecutionListener` to your test resources, which
 *   contains the name of this class, see
 *   [here](https://docs.junit.org/current/user-guide/#launcher-api-listeners-custom).
 *
 * * As a JUnit Jupiter extension, on single test classes, using {@link ExtendWith @ExtendWith}
 *   `( TestOutputDecorator.class )`.
 *
 * Don't use both approaches at the same time, else you'll get double headers/trailers.
 * 
 * **WARNING**: this uses Log4j, you need to enable the INFO level to see anything.
 *
 * <dl><dt>date</dt><dd>Jan 27, 2012</dd></dl>
 * @author brandizi
 *
 */
public class TestOutputDecorator implements TestExecutionListener, BeforeEachCallback, AfterEachCallback
{
	private Logger log = LogManager.getLogger ( this.getClass () );

	/**
	 * Common head/trail log reporter.
	 */
	private void decorateTestOutput ( String testNameStr )
	{
		log.info ( "|===== {}", testNameStr );
	}

	/**
	 * Mimics the JUnit 4 format, ie, method(class).
	 */
	private static String testName ( String className, String methodName ) {
		return methodName + "(" + className + ")";
	}

	/**
	 * Extract class/method to pass to {@link #testName(String, String)}. Fallback to
	 * {@link TestIdentifier#getDisplayName()}.
	 */
	private static String testName ( TestIdentifier testIdentifier )
	{
		TestSource src = testIdentifier.getSource ().orElse ( null );
		if ( src instanceof MethodSource msrc )
			return testName ( msrc.getClassName (), msrc.getMethodName () );
		return testIdentifier.getDisplayName ();
	}

	/**
	 * Extract class/method to pass to {@link #testName(String, String)}. Fallback to
	 * {@link ExtensionContext#getDisplayName()}.
	 * 
	 */
	private static String testName ( ExtensionContext context )
	{
		return context.getTestMethod ()
			.map ( Method::getName )
			.map ( mname -> testName ( context.getRequiredTestClass ().getName (), mname ) )
			.orElse ( context.getDisplayName () );
	}


	@Override
	public void executionStarted ( TestIdentifier testIdentifier )
	{
		if ( !testIdentifier.isTest () ) return;
		decorateTestOutput ( testName ( testIdentifier ) );
	}

	@Override
	public void executionFinished ( TestIdentifier testIdentifier, TestExecutionResult testExecutionResult )
	{
		if ( !testIdentifier.isTest () ) return;
		decorateTestOutput ( "/end: " + testName ( testIdentifier ) );
	}

	/**
	 * Used when this class is a Jupiter extension.
	 */
	@Override
	public void beforeEach ( ExtensionContext context )
	{
		decorateTestOutput ( testName ( context ) );
	}

	/**
	 * Used when this class is a Jupiter extension.
	 */
	@Override
	public void afterEach ( ExtensionContext context )
	{
		decorateTestOutput ( "/end: " + testName ( context ) );
	}
}
