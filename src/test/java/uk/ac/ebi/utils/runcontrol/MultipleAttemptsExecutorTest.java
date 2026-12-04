package uk.ac.ebi.utils.runcontrol;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.junit.jupiter.api.Test;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

/**
 * Tests for {@link MultipleAttemptsExecutor}.
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>9 Oct 2015</dd></dl>
 *
 */
public class MultipleAttemptsExecutorTest
{
	Logger log = LogManager.getLogger ( this.getClass () );
	
	int runCt = 0;
	
	/**
	 * Terminates at first attempt, no failure.
	 */
	@Test
	public void testWithoutEx ()
	{
		MultipleAttemptsExecutor executor = new MultipleAttemptsExecutor ( 
			3, 0, 1000, RuntimeException.class 
		);
		
		executor.execute ( new Runnable() 
		{
			@Override
			public void run () {
				log.info ( "Hello, World" );
				runCt++;
			}
		});
		
		assertThat ( runCt ).as ( "Run count" ).isEqualTo ( 1 );
	}
	
	/**
	 * Fails twice, then succeeds. 
	 */
	@Test
	public void testThirdAttempt ()
	{
		MultipleAttemptsExecutor executor = new MultipleAttemptsExecutor ( 
			3, 500, 4000, RuntimeException.class 
		);

		executor.execute ( new Runnable() 
		{
			@Override
			public void run () 
			{
				if ( ++runCt <= 2 ) throw new IllegalStateException ( "On-purpose exception #" + runCt );
				log.info ( "Hello, World" );
			}
		});

		assertThat ( runCt ).as ( "Run count" ).isEqualTo ( 3 );
	}

	/**
	 * Fails twice, never succeeds, terminates with an exception.
	 */
	@Test
	public void testFail ()
	{
		MultipleAttemptsExecutor executor = new MultipleAttemptsExecutor ( 
			2, 0, 1000, RuntimeException.class 
		);

		assertThatExceptionOfType ( IllegalStateException.class )
			.as ( "Exception from the executor after the last attempt" )
			.isThrownBy ( () -> executor.execute ( new Runnable() 
			{
				@Override
				public void run () {
					throw new IllegalStateException ( "On-purpose exception #" + (++runCt) );
				}
			}));
	}

}
