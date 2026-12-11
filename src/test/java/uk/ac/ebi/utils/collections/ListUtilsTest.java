package uk.ac.ebi.utils.collections;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>5 Apr 2023</dd></dl>
 *
 */
public class ListUtilsTest
{

	@Test
	public void testGetRow ()
	{
		String[] headers = new String [] { "name", "surname", "age", "height (cm)" };
		Object[] row = new Object[] { "Mr", "Bean", 42, 170.2 };
		
		OptionsMap rowMap = ListUtils.getRow ( headers, row );

		assertThat ( rowMap )
			.as ( "Result row" )
			.isNotNull ()
			.hasSize ( headers.length );
		
		verifyGetRow ( headers, row, rowMap );
	}

	@Test
	public void testGetRowNullRow ()
	{
		String[] headers = new String [] { "name", "surname", "age", "height (cm)" };
		Object[] row = new Object[] {};
		
		OptionsMap rowMap = ListUtils.getRow ( headers, row );

		assertThat ( rowMap )
			.as ( "Result row" )
			.isNotNull ()
			.isEmpty ();
	}

	@Test
	public void testGetRowPartialRow ()
	{
		String[] headers = new String [] { "name", "surname", "age", "height (cm)" };
		Object[] row = new Object[] { null, "Bean", 42 };
		
		OptionsMap rowMap = ListUtils.getRow ( headers, row );

		assertThat ( rowMap )
			.as ( "Result row" )
			.isNotNull ()
			.hasSize ( 2 );
			
		verifyGetRow ( headers, row, rowMap );
	}
	
	
	private void verifyGetRow ( String[] headers, Object[] row, OptionsMap rowMap )
	{
		int ncols = Math.min ( headers.length, row.length );
		for ( int j = 0; j < ncols; j++ )
		{
			String h = headers [ j ];
			
			assertThat ( rowMap.get ( h ) )
				.as ( "Result value for '%s'", h )
				.isEqualTo ( row [ j ] );
		}
	}
}
