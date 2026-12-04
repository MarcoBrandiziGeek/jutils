package uk.ac.ebi.utils.string;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * TODO: comment me!
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>22 May 2018</dd></dl>
 *
 */
public class StringSearchUtilsTest
{
	@Test
	public void testIndexOfAny ()
	{
		assertThat ( StringSearchUtils.indexOfAny ( "a test string", 2, ' ' ) )
			.as ( "indexOfAny() result" )
			.isEqualTo ( "a test".length () );
		assertThat ( StringSearchUtils.indexOfAny ( "a test string", 1, " te" ) )
			.as ( "indexOfAny() result (key in first pos)" )
			.isEqualTo ( 1 );
		assertThat ( StringSearchUtils.indexOfAny ( "_test string", 1, '_', 'z' ) )
			.as ( "indexOfAny() result (key before startPos)" )
			.isEqualTo ( -1 );
		assertThat ( StringSearchUtils.indexOfAny ( "A_test string", 0, ' ', '_' ) )
			.as ( "indexOfAny() result (second key)" )
			.isEqualTo ( 1 );
	}
}
