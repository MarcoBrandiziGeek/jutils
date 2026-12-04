package uk.ac.ebi.utils.ids;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

/**
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>4 Feb 2020</dd></dl>
 *
 */
public class IdUtilsTest
{
	private Logger log = LogManager.getLogger ( this.getClass () );
	
	@Test
	public void testHashUriSignature ()
	{
		String s = "Hello, World!";
		String hash = IdUtils.hashUriSignature ( s );
	
		log.info ( "Hash for \"{}\" is '{}'", s, hash );
		assertThat ( hash )
			.as ( "Hash for \"%s\"", s )
			.isNotNull ()
			.contains ( "65a8e27d8879283831b664bd8b7f0ad4" );
		
		// Just in case
		assertThat ( IdUtils.hashUriSignature ( s.toLowerCase () ) )
			.as ( "Hash for the lower-case string (should differ)" )
			.isNotEqualTo ( hash );
	}


	@Test
	public void testCreateCompactUUID ()
	{
		String id = IdUtils.createCompactUUID ();
		
		log.info ( "ID is '{}'", id );
		assertThat ( id )
			.as ( "Compact UUID" )
			.isNotNull ()
			.hasSize ( 22 );
		
		// Just in case
		IntStream.rangeClosed ( 1, 100 ).forEach ( 
			i -> assertThat ( IdUtils.createCompactUUID () )
				.as ( "New compact UUID #%d (shouldn't be a duplicate)", i )
				.isNotEqualTo ( id )
		);
	}
	
}
