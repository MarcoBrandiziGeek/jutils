
/*
 * __________
 * CREDITS
 * __________
 *
 * Team page: http://isatab.sf.net/
 * - Marco Brandizi (software engineer: ISAvalidator, ISAconverter, BII data management utility, BII model)
 * - Eamonn Maguire (software engineer: ISAcreator, ISAcreator configurator, ISAvalidator, ISAconverter,  BII data management utility, BII web)
 * - Nataliya Sklyar (software engineer: BII web application, BII model,  BII data management utility)
 * - Philippe Rocca-Serra (technical coordinator: user requirements and standards compliance for ISA software, ISA-tab format specification, BII model, ISAcreator wizard, ontology)
 * - Susanna-Assunta Sansone (coordinator: ISA infrastructure design, standards compliance, ISA-tab format specification, BII model, funds raising)
 *
 * Contributors:
 * - Manon Delahaye (ISA team trainee:  BII web services)
 * - Richard Evans (ISA team trainee: rISAtab)
 *
 *
 * ______________________
 * Contacts and Feedback:
 * ______________________
 *
 * Project overview: http://isatab.sourceforge.net/
 *
 * To follow general discussion: isatab-devel@list.sourceforge.net
 * To contact the developers: isatools@googlegroups.com
 *
 * To report bugs: http://sourceforge.net/tracker/?group_id=215183&atid=1032649
 * To request enhancements:  http://sourceforge.net/tracker/?group_id=215183&atid=1032652
 *
 *
 * __________
 * License:
 * __________
 *
 * This work is licenced under the Creative Commons Attribution-Share Alike 2.0 UK: England & Wales License. To view a copy of this licence, visit http://creativecommons.org/licenses/by-sa/2.0/uk/ or send a letter to Creative Commons, 171 Second Street, Suite 300, San Francisco, California 94105, USA.
 *
 * __________
 * Sponsors
 * __________
 * This work has been funded mainly by the EU Carcinogenomics (http://www.carcinogenomics.eu) [PL 037712] and in part by the
 * EU NuGO [NoE 503630](http://www.nugo.org/everyone) projects and in part by EMBL-EBI.
 */

package uk.ac.ebi.utils.reflection;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.ac.ebi.utils.reflection.ReflectionUtils.getTypeArguments;

import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Jan 16, 2008
 * @author brandizi
 *
 */
public class ReflectionUtilsTest
{
	
	private static abstract class A<T1, T2 extends Collection<T3>, T3> {}
	private static class B extends A<Integer, List<String>, String> {}
	private static class C<T3> extends A<Integer, List<T3>, T3> {}
	private static class D extends C<Integer> {}

	public static class TestClass {
		public String publicMethod ( String name ) {
			return "Hello " + name + "!";
		}

		protected String protectedMethod ( String name ) {
			return "Hello " + name + "!";
		}
	}
	
	@Test
	public void testGetTypeArguments () {
		List<Class<?>> args = getTypeArguments ( A.class, B.class );
		assertThat ( args )
			.as ( "getTypeArguments() result" )
			.isNotNull ()
			.hasSize ( 3 );

		assertThat ( args.get ( 0 ) )
			.as ( "getTypeArguments(), arg 0" )
			.isNotNull ()
			.isAssignableTo ( Integer.class );
		
		assertThat ( args.get ( 1 ) )
			.as ( "getTypeArguments(), arg 1" )
			.isNotNull ()
			.isAssignableTo ( List.class );
	}


	
	@Test
	public void testGetTypeArguments1 () {
		List<Class<?>> args = getTypeArguments ( A.class, D.class );
		assertThat ( args )
			.as ( "getTypeArguments() result, with intermediate class" )
			.isNotNull ()
			.hasSize ( 3 );

		assertThat ( args.get ( 2 ) )
			.as ( "getTypeArguments(), with intermediate class, arg 2" )
			.isNotNull ()
			.isAssignableTo ( Integer.class );
	}

	
	@Test
	public void testGetTypeArguments2 () {
		List<Class<?>> args = getTypeArguments ( A.class, C.class );
		assertThat ( args )
			.as ( "getTypeArguments() result, with generic class" )
			.isNotNull ()
			.hasSize ( 3 );

		assertThat ( args.get ( 2 ) )
			.as ( "getTypeArguments(), with generic class, arg 2 (should be unresolved)" )
			.isNull ();
	}
	
	@Test
	public void testInvoke ()
	{
		TestClass test = new TestClass ();
		
		String result = ReflectionUtils.invoke ( test, "publicMethod", new Class<?> [] { String.class }, "World" );
		assertThat ( result )
			.as ( "invoke() result" )
			.isEqualTo ( "Hello World!" );

		result = ReflectionUtils.invoke ( test, "protectedMethod", new Class<?> [] { String.class }, "World" );
		assertThat ( result )
			.as ( "invoke() result (protected method)" )
			.isEqualTo ( "Hello World!" );
	}
}
