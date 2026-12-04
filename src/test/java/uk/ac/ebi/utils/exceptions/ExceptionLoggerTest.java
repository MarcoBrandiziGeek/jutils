package uk.ac.ebi.utils.exceptions;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 *
 * @author joji c unnunni
 * @author Marco Brandizi
 * <dl><dt>Date:</dt><dd>22 Aug 2022</dd></dl>
 *
 */
public class ExceptionLoggerTest
{
	/** 
	 * The logger output is captured from stdout (the test Log4j configuration uses `follow: true` for the 
	 * console, so that the redirection is honoured).
	 */
	private PrintStream originalOut;
	private final ByteArrayOutputStream outBuffer = new ByteArrayOutputStream ();

	/** This shows the typical way you're going to use it **/
	private final ExceptionLogger exlog = ExceptionLogger.getLogger ( getClass () );
	
	/** Not much need to change it all the time **/
	private final RuntimeException testEx = new RuntimeException ( "raised on-purpose" );

	
	@BeforeEach
	public void captureStdOut ()
	{
		originalOut = System.out;
		System.setOut ( new PrintStream ( outBuffer, true ) );
	}

	@AfterEach
	public void restoreStdOut ()
	{
		System.setOut ( originalOut );
	}
	
	/** 
	 * Mutes stdout during the tests, in case of failure, the AssertJ messages report the captured output. 
	 */
	private String getOutput ()
	{
		System.out.flush ();
		return outBuffer.toString ();
	}
	
	@Test
	public void testBasics ()
	{
		var msg = "Testing the Runtime Exception Logger";
		exlog.logEx ( msg, testEx );

		var out = getOutput ();
		
		assertThat ( out )
			.as ( "Error message in the logger output" )
			.contains ( msg + ". Error: " + testEx.getMessage () );
		
		assertThat ( out )
			.as ( "Debug details in the logger output" )
			.contains ( msg + ". Details:", "java.lang.RuntimeException: " + testEx.getMessage () );

	}
	
	@Test
	public void testParams ()
	{
		var msgPrefix = "Testing the Runtime Exception Logger, with params:";
		String p1 = "Hello", p2 = "World";
		
		exlog.logEx ( msgPrefix + " {}, {}", testEx, p1, p2 );

		var out = getOutput ();

		assertThat ( out )
			.as ( "Error message in the logger output" )
			.contains ( format ( "%s %s, %s. Error: %s", msgPrefix, p1, p2, testEx.getMessage () ) );
		
		assertThat ( out )
			.as ( "Debug details in the logger output" )
			.contains ( 
				format ( "%s %s, %s. Details:", msgPrefix, p1, p2 ),
				"java.lang.RuntimeException: " + testEx.getMessage ()
			);
		
	}
	

	/**
	 * Not so necessary (tested by default invocations), but just in case.
	 */
	@Test
	public void testCustomTails ()
	{
		var msgPrefix = "Testing the Runtime Exception Logger, with params:";
		String p1 = "Hello", p2 = "World";
		String errTailPrefix = ". The error is:", debugTail = ". The details are:";
		
		exlog.logEx ( msgPrefix + " {}, {}", errTailPrefix + " {}", debugTail, testEx, p1, p2 );

		var out = getOutput ();

		assertThat ( out )
			.as ( "Error message in the logger output" )
			.contains ( format ( 
				"%s %s, %s%s %s", 
				msgPrefix, p1, p2, errTailPrefix, testEx.getMessage () 
			));
		
		assertThat ( out )
			.as ( "Debug details in the logger output" )
			.contains ( 
				format ( "%s %s, %s%s", msgPrefix, p1, p2, debugTail ),
				"java.lang.RuntimeException: " + testEx.getMessage ()
			);
	}

}