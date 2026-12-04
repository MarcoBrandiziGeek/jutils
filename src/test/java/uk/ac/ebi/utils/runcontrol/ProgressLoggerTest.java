package uk.ac.ebi.utils.runcontrol;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.Test;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

/**
 * @author brandizi
 * <dl><dt>Date:</dt><dd>22 May 2019</dd></dl>
 *
 */
public class ProgressLoggerTest
{
	private Logger log = LogManager.getLogger ( this.getClass () );
	
	@Test
	public void testProgressLogger ()
	{
		// Stdout redirection
		PrintStream outBkp = System.out;
		ByteArrayOutputStream outBuf = new ByteArrayOutputStream ();
		System.setOut ( new PrintStream ( outBuf ) );

		ProgressLogger progTracker = new ProgressLogger ( 100 );
		progTracker.update ( 100 );
		progTracker.updateWithIncrement (); // 101
		progTracker.updateWithIncrement ( 100 ); // 201
		progTracker.updateWithIncrement ( 50 ); // 251
		
		for ( int i = 1; i <= 49; i++ ) progTracker.updateWithIncrement (); // 300 

		System.setOut ( outBkp );  // restore the original output
		
		String outStr = outBuf.toString ();
		
		log.info ( "Output from the progress logger:\n\n-------------------\n{}-------------------\n", outStr );
		
		assertThat ( outStr )
			.as ( "Progress logger output" )
			.contains ( "100 items processed", "201 items processed", "300 items processed" )
			.doesNotContain ( "101 items processed", "251 items processed", "270 items processed" );
	}


	@Test
	public void testPercentProgressLogger ()
	{
		// Stdout redirection
		PrintStream outBkp = System.out;
		ByteArrayOutputStream outBuf = new ByteArrayOutputStream ();
		System.setOut ( new PrintStream ( outBuf ) );

		PercentProgressLogger progTracker = new PercentProgressLogger ( "{}% of items processed", 1000 );
		progTracker.update ( 100 );
		progTracker.updateWithIncrement ( 50 ); // 150
		progTracker.updateWithIncrement ( 300 ); // 450
		progTracker.updateWithIncrement ( 5 ); // 455
		progTracker.updateWithIncrement ( 545 ); // 1000

		System.setOut ( outBkp );  // restore the original output
		
		String outStr = outBuf.toString ();
		
		log.info ( "Output from the progress logger:\n\n-------------------\n{}-------------------\n", outStr );
		
		assertThat ( outStr )
			.as ( "Percent progress logger output" )
			.contains ( "10% of items processed", "45% of items processed", "100% of items processed" )
			.doesNotContain ( "15% of items processed" );
	}
	
	@Test
	public void testCustomReportAction ()
	{
		// Stdout redirection
		PrintStream outBkp = System.out;
		ByteArrayOutputStream outBuf = new ByteArrayOutputStream ();
		System.setOut ( new PrintStream ( outBuf ) );
		
		PercentProgressLogger progTracker = new PercentProgressLogger ( "{}% of items processed", 1000 );
		progTracker.appendProgressReportAction ( 
			(oldp, newp) -> log.info ( "custom progress report action: {}%", newp )
		);
		progTracker.update ( 100 );

		System.setOut ( outBkp );  // restore the original output
		
		String outStr = outBuf.toString ();
		
		log.info ( "Output from the progress logger:\n\n-------------------\n{}-------------------\n", outStr );
		
		assertThat ( outStr )
			.as ( "Progress logger output, with custom report action" )
			.contains ( "10% of items processed", "custom progress report action: 10%" );
	}
	
}
