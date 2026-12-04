package uk.ac.ebi.utils.opt.io;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;

import org.junit.jupiter.api.Test;

/**
 * TODO: comment me!
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>12 Nov 2016</dd></dl>
 *
 */
public class IOUtilsTest
{
	@Test
	public void testReadResource () throws IOException
	{
		String result = IOUtils.readResource ( "log4j2-test.yaml" );
		assertThat ( result ).as ( "readResource( path ) result" ).contains ( "Configuration:" );
	}

	@Test
	public void testReadResourceWithClass () throws IOException
	{
		String result = IOUtils.readResource ( IOUtilsTest.class, "log4j2-test.yaml" );
		assertThat ( result ).as ( "readResource( class, path ) result" ).contains ( "Configuration:" );
	}

	
	@Test
	public void testGetMD5FromString ()
	{
		assertThat ( IOUtils.getMD5 ( "Hello, World!" ) )
			.as ( "getMD5() result" )
			.isEqualTo ( "65a8e27d8879283831b664bd8b7f0ad4" );
	}
	
}
