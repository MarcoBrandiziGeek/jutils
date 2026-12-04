package uk.ac.ebi.utils.time;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import com.machinezoo.noexception.Exceptions;

/**
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>11 Jan 2021</dd></dl>
 *
 */
public class XStopWatchTest
{
	@Test
	public void testResumeOrStart () throws InterruptedException
	{
		XStopWatch chrono = new XStopWatch ();
		chrono.resumeOrStart ();
		assertThat ( chrono.isStarted () ).as ( "Started after resumeOrStart()" ).isTrue ();
		
		Thread.sleep ( 1000 );
		long t1 = chrono.getTime ( TimeUnit.SECONDS );
		assertThat ( t1 ).as ( "Measured time" ).isGreaterThanOrEqualTo ( 1 );

		chrono.suspend ();
		Thread.sleep ( 1000 );
		assertThat ( chrono.getTime ( TimeUnit.SECONDS ) )
			.as ( "Measured time after suspension" )
			.isEqualTo ( t1 );
		
		// Resumes from suspension
		chrono.resumeOrStart ();
		assertThat ( chrono.isStarted () ).as ( "Resumed after resumeOrStart()" ).isTrue ();
		
		Thread.sleep ( 1000 );
		chrono.stop ();
		assertThat ( chrono.getTime ( TimeUnit.SECONDS ) )
			.as ( "Measured time after suspension+stop" )
			.isGreaterThanOrEqualTo ( t1 + 1 );
		
		chrono.resumeOrStart ();
		assertThat ( chrono.isStarted () ).as ( "Restarted after resumeOrStart()" ).isTrue ();
		Thread.sleep ( 1000 );
		assertThat ( chrono.getTime ( TimeUnit.SECONDS ) )
			.as ( "Measured time after 2nd restart" )
			.isGreaterThanOrEqualTo ( 1 );
	}
	
	@Test
	public void testMultipleCalls () throws InterruptedException
	{
		XStopWatch chrono = new XStopWatch ();
		chrono.start ();
		assertThat ( chrono.isStarted () ).as ( "Started after start()" ).isTrue ();

		Thread.sleep ( 1000 );
		assertThat ( chrono.getTime ( TimeUnit.SECONDS ) )
			.as ( "Measured time" )
			.isGreaterThanOrEqualTo ( 1 );
		
		chrono.resumeOrStart ();
		assertThat ( chrono.isStarted () ).as ( "Still started after resumeOrStart()" ).isTrue ();

		Thread.sleep ( 1000 );
		chrono.stop ();
		assertThat ( chrono.isStarted () ).as ( "Started after stop()" ).isFalse ();
		assertThat ( chrono.getTime ( TimeUnit.SECONDS ) )
			.as ( "Measured time, 2nd check" )
			.isGreaterThanOrEqualTo ( 2 );

		// Restarts from 0
		chrono.restart ();
		assertThat ( chrono.isStarted () ).as ( "Started after restart()" ).isTrue ();
		Thread.sleep ( 1000 );
		assertThat ( chrono.getTime ( TimeUnit.SECONDS ) )
			.as ( "Measured time after restart" )
			.isGreaterThanOrEqualTo ( 1 );
		
		// Restarts a non-stopped watch
		chrono.restart ();
		Thread.sleep ( 1000 );
		assertThat ( chrono.getTime ( TimeUnit.SECONDS ) )
			.as ( "Measured time after 2nd restart" )
			.isGreaterThanOrEqualTo ( 1 );
	}

	
	@Test
	public void testProfiling () throws InterruptedException
	{
		// You can pass your own code as profile ( () -> <code> )
		// Here, we've it wrapped in the exception sneaking mechanism 
		long t1 = XStopWatch.profile ( Exceptions.sneak ().runnable ( () -> Thread.sleep ( 1000 ) ) );
		assertThat ( t1 ).as ( "Profiled time" ).isGreaterThanOrEqualTo ( 1000 );
	}
}
