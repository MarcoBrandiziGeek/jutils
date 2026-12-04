package uk.ac.ebi.utils.xml;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>29 Mar 2018</dd></dl>
 *
 */
public class XPathReaderTest
{
	@Test
	public void testBasics ()
	{
		String xml =
			"<Person id = '123'>\n" + 
			"  <name>John</name>\n" + 
			"  <surname>Smith</surname>\n" + 
			"  <age>28</age>\n" + 
			"</Person>";
		
		XPathReader xr = new XPathReader ( xml );
		
		assertThat ( xr.readString ( "/Person/name" ) ).as ( "Fetched name" ).isEqualTo ( "John" );
		assertThat ( xr.readInt ( "/Person/age" ) ).as ( "Fetched age" ).isEqualTo ( 28 );
		assertThat ( xr.readInt ( "/Person/@id" ) ).as ( "Fetched id" ).isEqualTo ( 123 );
	}
}
