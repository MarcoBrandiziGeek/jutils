package uk.ac.ebi.utils.collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link CollectionsUtils}.
 *
 * @author Marco Brandizi
 * <dl><dt>Date:</dt><dd>16 Apr 2024</dd></dl>
 *
 */
public class CollectionsUtilsTest
{
	@Test
	public void testAsUnmodifiableSet ()
	{
		String s = "Hello, World";
		Set<String> set = CollectionsUtils.asUnmodifiableSet ( s );
		
		assertThat ( set )
			.as ( "Result set" )
			.isNotNull ()
			.containsExactly ( s );
		
		assertThatExceptionOfType ( UnsupportedOperationException.class )
			.as ( "Set looks modifiable!" )
			.isThrownBy ( () -> set.add ( "Another" ) );
	}

	@Test
	public void testAsUnmodifiableSetWithSet ()
	{
		Set<Integer> testSet = Set.of ( 1, 2, 3 );
		Set<Integer> set = CollectionsUtils.asUnmodifiableSet ( testSet );
		
		assertThat ( set )
			.as ( "Result set" )
			.isNotNull ()
			.isEqualTo ( testSet );
		
		assertThatExceptionOfType ( UnsupportedOperationException.class )
			.as ( "Set looks modifiable!" )
			.isThrownBy ( () -> set.add ( 100 ) );
	}

	@Test
	public void testAsUnmodifiableSetWithNull ()
	{
		Set<String> set = CollectionsUtils.asUnmodifiableSet ( null );
		
		assertThat ( set )
			.as ( "Result set" )
			.isNotNull ()
			.isEmpty ();
		
		assertThatExceptionOfType ( UnsupportedOperationException.class )
			.as ( "Set looks modifiable!" )
			.isThrownBy ( () -> set.add ( "Another" ) );
	}	

	@Test
	public void testAsUnmodifiableSetWithCollection ()
	{
		List<Integer> testList = List.of ( 1, 2, 3 );
		Set<Integer> set = CollectionsUtils.asUnmodifiableSet ( testList );
		
		assertThat ( set )
			.as ( "Result set" )
			.isNotNull ()
			.containsExactlyInAnyOrderElementsOf ( testList );
		
		assertThatExceptionOfType ( UnsupportedOperationException.class )
			.as ( "Set looks modifiable!" )
			.isThrownBy ( () -> set.add ( 100 ) );
	}
	
	
	@Test
	public void testAsUnmodifiableList ()
	{
		String s = "Hello, World";
		List<String> list = CollectionsUtils.asUnmodifiableList ( s );
		
		assertThat ( list )
			.as ( "Result list" )
			.isNotNull ()
			.containsExactly ( s );
		
		assertThatExceptionOfType ( UnsupportedOperationException.class )
			.as ( "List looks modifiable!" )
			.isThrownBy ( () -> list.add ( "Another" ) );
	}

	@Test
	public void testAsUnmodifiableListWithList ()
	{
		List<Integer> testList = List.of ( 1, 2, 3 );
		List<Integer> list = CollectionsUtils.asUnmodifiableList ( testList );
		
		assertThat ( list )
			.as ( "Result list" )
			.isNotNull ()
			.isEqualTo ( testList );
		
		assertThatExceptionOfType ( UnsupportedOperationException.class )
			.as ( "List looks modifiable!" )
			.isThrownBy ( () -> list.add ( 100 ) );
	}

	@Test
	public void testAsUnmodifiableListWithNull ()
	{
		List<String> list = CollectionsUtils.asUnmodifiableList ( null );
		
		assertThat ( list )
			.as ( "Result list" )
			.isNotNull ()
			.isEmpty ();
		
		assertThatExceptionOfType ( UnsupportedOperationException.class )
			.as ( "List looks modifiable!" )
			.isThrownBy ( () -> list.add ( "First" ) );
	}
	
	@Test
	public void testAsUnmodifiableListWithCollection ()
	{
		Set<Integer> testSet = Set.of ( 1, 2, 3 );
		List<Integer> list = CollectionsUtils.asUnmodifiableList ( testSet );
		
		assertThat ( list )
			.as ( "Result list" )
			.isNotNull ()
			.containsExactlyInAnyOrderElementsOf ( testSet );
		
		assertThatExceptionOfType ( UnsupportedOperationException.class )
			.as ( "List looks modifiable!" )
			.isThrownBy ( () -> list.add ( 100 ) );
	}
	
	
	
	@Test
	public void testAsSet ()
	{
		String s = "Hello, World";
		Set<String> set = CollectionsUtils.asSet ( s );
		
		assertThat ( set )
			.as ( "Result set" )
			.isNotNull ()
			.containsExactly ( s );
		
		set.add ( "Another" );
		assertThat ( set )
			.as ( "Returned set after add()" )
			.hasSize ( 2 );
	}

	@Test
	public void testAsSetWithSet ()
	{
		Set<Integer> testSet = Set.of ( 1, 2, 3 );
		testSet = new HashSet<> ( testSet );
		Set<Integer> set = CollectionsUtils.asSet ( testSet );
		
		assertThat ( set )
			.as ( "Result set" )
			.isNotNull ()
			.isEqualTo ( testSet );
		
		set.add ( 100 );
		assertThat ( set )
			.as ( "Returned set after add()" )
			.hasSize ( 4 );
		assertThat ( testSet )
			.as ( "Original set after add() on the returned one (it should be the same)" )
			.hasSize ( 4 );
	}

	@Test
	public void testAsSetWithNull ()
	{
		Set<String> set = CollectionsUtils.asSet ( null );
		
		assertThat ( set )
			.as ( "Result set" )
			.isNotNull ()
			.isEmpty ();
		
		set.add ( "First" );
		assertThat ( set )
			.as ( "Returned set after add()" )
			.isNotEmpty ();
	}	

	@Test
	public void testAsSetWithCollection ()
	{
		List<Integer> testList = List.of ( 1, 2, 3 );
		Set<Integer> set = CollectionsUtils.asSet ( testList );
		
		assertThat ( set )
			.as ( "Result set" )
			.isNotNull ()
			.containsExactlyInAnyOrderElementsOf ( testList );
		
		set.add ( 100 );
		assertThat ( set )
			.as ( "Returned set after add()" )
			.hasSize ( 4 );
	}
	
	
	@Test
	public void testAsList ()
	{
		String s = "Hello, World";
		List<String> list = CollectionsUtils.asList ( s );
		
		assertThat ( list )
			.as ( "Result list" )
			.isNotNull ()
			.containsExactly ( s );
		
		list.remove ( 0 );
		assertThat ( list )
			.as ( "Returned list after remove()" )
			.isEmpty ();
	}

	@Test
	public void testAsListWithList ()
	{
		List<Integer> testList = new LinkedList<> ( List.of ( 1, 2, 3 ) );
		List<Integer> list = CollectionsUtils.asList ( testList );
		
		assertThat ( list )
			.as ( "Result list" )
			.isNotNull ()
			.isEqualTo ( testList );
				
		list.add ( 100 );
		assertThat ( list )
			.as ( "Returned list after add()" )
			.hasSize ( 4 );
		assertThat ( testList )
			.as ( "Original list after add() on the returned one (it should be the same)" )
			.hasSize ( 4 );
	}

	@Test
	public void testAsListWithNull ()
	{
		List<String> list = CollectionsUtils.asList ( null );
		
		assertThat ( list )
			.as ( "Result list" )
			.isNotNull ()
			.isEmpty ();
		
		list.add ( "First" );
		assertThat ( list )
			.as ( "Returned list after add()" )
			.isNotEmpty ();
	}
	
	@Test
	public void testAsListWithCollection ()
	{
		Set<Integer> testSet = Set.of ( 1, 2, 3 );
		List<Integer> list = CollectionsUtils.asList ( testSet );
		
		assertThat ( list )
			.as ( "Result list" )
			.isNotNull ()
			.containsExactlyInAnyOrderElementsOf ( testSet );
		
		list.remove ( 0 );
		assertThat ( list )
			.as ( "Returned list after remove()" )
			.hasSize ( 2 );
	}
}
