package uk.ac.ebi.utils.collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.apache.commons.lang3.mutable.MutableBoolean;
import org.junit.jupiter.api.Test;

import com.google.common.base.Functions;

/**
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>16 Sep 2020</dd></dl>
 *
 */
public class OptionsMapTest
{	
	private static final Map<String, Object> REF_OPTS = Map.of (
		"opt.str", "Value A",
		"opt.int", 42,
		"opt.dbl", 10.5,
		"opt.obj", new MutableBoolean ( true )
	);
	
	// The new map is just because Map.of() created a read-only map and 
	// we have tests changing it. Normally you have a modifiable map 
	private OptionsMap opts = OptionsMap.from ( new HashMap<> ( REF_OPTS ) );
	
	@Test
	public void testBasics ()
	{
		assertThat ( opts )
			.as ( "OptionsMap" )
			.hasSameSizeAs ( REF_OPTS )
			.containsEntry ( "opt.int", REF_OPTS.get ( "opt.int" ) );
		assertThat ( opts.get ( "opt.str" ) )
			.as ( "opt.str" )
			.isInstanceOf ( String.class );
	}

	@Test
	public void testGetNum ()
	{
		assertThat ( opts.getInt ( "opt.int" ) )
			.as ( "opt.int" )
			.isEqualTo ( REF_OPTS.get ( "opt.int" ) );
		assertThat ( opts.getDouble ( "opt.dbl" ) )
			.as ( "opt.dbl" )
			.isEqualTo ( REF_OPTS.get ( "opt.dbl" ) );
	}
	
	@Test
	public void testGetDefaults ()
	{
		assertThat ( opts.getInt ( "opt.int", -1 ) )
			.as ( "opt.int with default" )
			.isEqualTo ( REF_OPTS.get ( "opt.int" ) );
		assertThat ( opts.getInt ( "opt.foo", -1 ) )
			.as ( "Default for missing option" )
			.isEqualTo ( -1 );
	}

	@Test
	public void testGetString ()
	{
		assertThat ( opts.getString ( "opt.str" ) )
			.as ( "opt.str" )
			.isEqualTo ( REF_OPTS.get ( "opt.str" ) );
	}

	@Test
	public void testFailOnWrongType ()
	{
		assertThatExceptionOfType ( ClassCastException.class )
			.as ( "getString() on a non-string option" )
			.isThrownBy ( () -> opts.getString ( "opt.obj" ) );
	}
	
	@Test
	public void testCustomConverters ()
	{
		// as-is conversion with facilitated type cast.
		MutableBoolean obj = opts.getOpt ( "opt.obj" );
		assertThat ( obj )
			.as ( "opt.obj, as-is" )
			.isEqualTo ( REF_OPTS.get ( "opt.obj" ) );

		// Our own conversion
		int [] v = new int [] { 1, 2 };
		opts.put ( "opt.pair", v [ 0 ] + "," + v [ 1 ] );
		Function<String, int[]> converter = s -> {
			String[] sa = s.split ( "," );
			return new int [] { Integer.parseInt ( sa [ 0 ] ), Integer.parseInt ( sa [ 1 ] ) }; 
		};
		int[] pair = opts.getOpt ( "opt.pair", converter );
		assertThat ( pair )
			.as ( "opt.pair, custom conversion" )
			.containsExactly ( v );

		// default
		final var defaultVal = "foo value";
		String fooVal = opts.getOpt ( "opt.foo", defaultVal, Functions.identity () );
		assertThat ( fooVal )
			.as ( "opt.foo, with default and conversion" )
			.isEqualTo ( defaultVal );
	}
	
	@Test
	public void testCreateEmpty ()
	{
		var opts = OptionsMap.create ();
		assertThat ( opts )
			.as ( "New options" )
			.isEmpty ();

		String fooName = "fooOpt", fooValue = "fooValue";
		
		opts.put ( fooName, fooValue );
		assertThat ( opts )
			.as ( "Options after put()" )
			.hasSize ( 1 )
			.containsEntry ( fooName, fooValue );
	}
}
