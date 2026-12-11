package uk.ac.ebi.utils.exceptions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static uk.ac.ebi.utils.exceptions.ExceptionUtils.getSignificantException;
import static uk.ac.ebi.utils.exceptions.ExceptionUtils.getSignificantMessage;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.junit.jupiter.api.Test;

/**
 * @author brandizi
 * <dl><dt>Date:</dt><dd>28 Aug 2018</dd></dl>
 *
 */
public class ExceptionUtilsTest
{
	@Test
	public void testBuildEx ()
	{
		RuntimeException ex = ExceptionUtils.buildEx ( 
			RuntimeException.class, "A test exception with param having value: %.1f param", 10.5 
		);
		
		assertThat ( ex )
			.as ( "Built exception" )
			.hasMessageContaining ( "10.5 param" );
	}

	@Test
	public void testBuildExCause ()
	{
		RuntimeException ex = ExceptionUtils.buildEx ( 
			RuntimeException.class, new IOException (), 
			"A test exception with param having value: %.1f param", 
			10.5 
		);
		
		assertThat ( ex )
			.as ( "Built exception" )
			.hasMessageContaining ( "10.5 param" )
			.hasCauseInstanceOf ( IOException.class );
	}

	@Test
	public void testBuildExCauseUncheckedEx ()
	{
		var originalEx = new IOException ( "Original I/O error" );
		UncheckedIOException ex = ExceptionUtils.buildEx ( 
			UncheckedIOException.class, originalEx, 
			"A wrapped I/O exception: %s",
			originalEx.getMessage ()
		);
		
		assertThat ( ex )
			.as ( "Built wrapper exception" )
			.hasMessageContainingAll ( "A wrapped I/O exception", originalEx.getMessage () );
		assertThat ( ex.getCause () )
			.as ( "Wrapper exception's cause" )
			.isSameAs ( originalEx );
	}
	
	
	@Test
	public void testThrowEx ()
	{
		assertThatExceptionOfType ( Exception.class )
			.as ( "Exception from throwEx()" )
			.isThrownBy ( () -> ExceptionUtils.throwEx ( Exception.class, "Test Exception" ) );
	}


	@Test
	public void testThrowExUnchecked ()
	{
		assertThatExceptionOfType ( RuntimeException.class )
			.as ( "Exception from throwEx()" )
			.isThrownBy ( () -> ExceptionUtils.throwEx ( 
				RuntimeException.class, new IOException (), "Test Exception with %s param", "foo" 
			));
	}
	

	/// Tests a {@link NumberFormatException}, which doesn't accept a cause in its constructor.
	/// The helper uses {@link Throwable#initCause(Throwable)} to set the cause of the generated
	/// exception.
	@Test
	public void testBuildExCauseWithoutConstructor ()
	{
		NumberFormatException ex = new NumberFormatException ( "Exception that doesn't accept a cause in its constructor" );
		String msgTpl = "Parent Exception. Child message is: %s";
		NumberFormatException parentEx = ExceptionUtils.buildEx (
			ex, msgTpl, ex.getMessage ()
		);
		
		assertThat ( parentEx.getCause () )
			.as ( "Parent exception's cause" )
			.isNotNull ();
		assertThat ( parentEx )
			.as ( "Parent exception" )
			.hasMessage ( msgTpl, ex.getMessage () );
	}
	

	@Test
	public void testGetSignificantException ()
	{
		var msg = "I've a message!";
		var ex1 = new Exception ( "I've a message!" );
		var ex2 = new Exception ( null, ex1 );
		var ex3 = new Exception ( null, ex2 );
		
		assertThat ( getSignificantException ( ex3 ) )
			.as ( "getSignificantException() result" )
			.isSameAs ( ex1 );
		assertThat ( getSignificantMessage ( ex3 ) )
			.as ( "getSignificantMessage() result" )
			.isEqualTo ( msg );
		
		var exNull = new Exception ( null, new Exception ( (String) null ) );
		assertThat ( getSignificantException ( exNull ) )
			.as ( "getSignificantException() for exceptions without messages" )
			.isNull ();
	}
	

	@Test
	public void testCauseMessageInjection ()
	{
		var cause = new Exception ( "some weird error" );
	
		var ex = ExceptionUtils.buildEx ( RuntimeException.class, cause, "Something happened down here: $cause." );
		assertThat ( ex )
			.as ( "Exception with $cause in the message" )
			.hasMessageContaining ( "here: " + cause.getMessage () + "." );

		ex = ExceptionUtils.buildEx ( RuntimeException.class, cause, "Something happened down here: ${cause}" );
		assertThat ( ex )
			.as ( "Exception with ${cause} in the message" )
			.hasMessageEndingWith ( "here: " + cause.getMessage () );
	}
}
