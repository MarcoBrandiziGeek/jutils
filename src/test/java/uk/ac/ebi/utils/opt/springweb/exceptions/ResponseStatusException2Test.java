package uk.ac.ebi.utils.opt.springweb.exceptions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import org.junit.jupiter.api.Test;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

/**
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>9 Jun 2021</dd></dl>
 *
 */
public class ResponseStatusException2Test
{
	private Logger log = LogManager.getLogger ( this.getClass () );

	@Test
	public void testFull ()
	{
		var reason = "User not found";
		var ex = new ResponseStatusException2 ( 
			NOT_FOUND, reason, new RuntimeException ( "foo error" )
		);
		assertThat ( ex ).as ( "Exception" ).hasMessage ( reason + " (HTTP " + NOT_FOUND + ")" );
	}

	@Test
	public void testCodeMsg ()
	{
		var reason = "User not found";
		var ex = new ResponseStatusException2 ( NOT_FOUND.value (), reason, null );
		assertThat ( ex ).as ( "Exception" ).hasMessage ( reason + " (HTTP " + NOT_FOUND + ")" );
	}


	@Test
	public void testCodeNoMsg ()
	{
		var ex = new ResponseStatusException2 ( NOT_FOUND, null, null );
		assertThat ( ex ).as ( "Exception" ).hasMessage ( NOT_FOUND.getReasonPhrase () + " (HTTP " + NOT_FOUND + ")" );
	}

	@Test
	public void testUnknownCodeNoMsg ()
	{
		var code = 520;
		var ex = new ResponseStatusException2 ( code, null, null );
		assertThat ( ex ).as ( "Exception" ).hasMessage ( "HTTP " + code );
	}
	
}
