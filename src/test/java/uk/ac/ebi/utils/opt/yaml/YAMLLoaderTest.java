package uk.ac.ebi.utils.opt.yaml;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.core.env.StandardEnvironment;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.exc.UnrecognizedPropertyException;
import uk.ac.ebi.utils.opt.config.YAMLLoader;

/**
 * Several examples of use here, see also the test files in src/test/resources/yaml-utils
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>15 Jun 2022</dd></dl>
 *
 */
public class YAMLLoaderTest
{
	private Logger log = LogManager.getLogger ( this.getClass () );

	private static final String TEST_DATA_DIR = "target/test-classes/yaml-utils/";
	
	/**
	 * Example of POIO onto which we map some of the test files.
	 * 
	 * @see {@link YAMLLoaderTest#testMapping()}
	 *
	 */
	private static class TestTarget
	{
		private String name, description;
		private Double version;
		private Set<String> options;
		
		private TestTarget child;
		
		// You don't need any setter (or getter, for what matters), the Jackson libs 
		// use reflection to find private fields.
		//
		
		public String getName ()
		{
			return name;
		}
		public String getDescription ()
		{
			return description;
		}
		public Double getVersion ()
		{
			return version;
		}
		public Set<String> getOptions ()
		{
			return options;
		}
		public TestTarget getChild ()
		{
			return child;
		}
		
		
		@Override
		public String toString ()
		{
			return String.format ( 
				"TestTarget{name: %s, description: %s, version: %s, options: %s, child: %s}", 
				name, description, version, options, child 
			);
		}
		
		
	}
	
	
	@Test
	@SuppressWarnings ( "unchecked" )
	public void testBasicMapping ()
	{
		Map<String, Object> jso = YAMLLoader.loadYAMLFromFile ( TEST_DATA_DIR + "basic.yml", HashMap.class );

		assertThat ( jso )
			.as ( "Loaded YAML" )
			.containsEntry ( "name", "Jon" )
			.containsEntry ( "surname", "Doe" );

		var addresses = (List<Map<String, Object>>) jso.get ( "addresses" );
		assertThat ( addresses )
			.as ( "addresses" )
			.isNotNull ()
			.hasSize ( 2 )
			.extracting ( a -> a.get ( "town" ) )
			.as ( "addresses' towns" )
			.contains ( "Somewhereland" );
	}
	
	/**
	 * Shows how to use {@link YAMLLoader#INCLUDES_FIELD} to include a file from another.
	 * 
	 * The result is a merge of properties. If properties are repeated downstream, they override the parent's
	 * values, unless {@link YAMLLoader#MERGE_SUFFIX the merge directive} is used (see {@link #testInclusionMerge()}). 
	 */
	@Test
	@SuppressWarnings ( "unchecked" )
	public void testInclusion ()
	{
		Map<String, Object> jso = YAMLLoader.loadYAMLFromFile ( TEST_DATA_DIR + "inclusion-main.yml", HashMap.class );
		assertThat ( jso )
			.as ( "Loaded YAML, with inclusions" )
			.containsEntry ( "app name", "The Super Cool App" )
			.containsEntry ( "options", "default options" )
			.containsEntry ( "more options", "advanced options" )
			.containsEntry ( "yet more options", "WTH you want" );
		assertThat ( (Double) jso.get ( "version" ) )
			.as ( "Overridden version" )
			.isEqualTo ( 3.0d );
	}

	/**
	 * Tests the use of the {@link YAMLLoader#MERGE_SUFFIX merge directive} to merge parent fields and fields in the included files.
	 * The merge behaviour for a field is enabled by appending this suffix to its name.
	 */
	@Test
	@SuppressWarnings ( "unchecked" )	
	public void testInclusionMerge ()
	{
		Map<String, Object> jso = YAMLLoader.loadYAMLFromFile ( TEST_DATA_DIR + "merge-inclusion-main.yml", HashMap.class );
		log.debug ( "Result: {}", jso );
		
		assertThat ( jso )
			.as ( "Loaded YAML, with merged inclusions" )
			.containsEntry ( "name", "The Super Cool App" );
		
		// A mix of 'options' and 'options @merge' is used in the files
		var opts = (Collection<String>) jso.get ( "options" );
		var expectedOpts = Set.of ( "default options", "advanced options", "looking-for-trouble options" );
		assertThat ( opts )
			.as ( "Merged 'options'" )
			.hasSameElementsAs ( expectedOpts );
	}

	/**
	 * Mapping to POJO. This is one of the main usage. Note that the mapping happens after inclusions, merges and interpolations.
	 */
	@Test
	public void testMapping ()
	{
		TestTarget cfg = YAMLLoader.loadYAMLFromFile ( TEST_DATA_DIR + "merge-inclusion-main.yml", TestTarget.class );

		log.info ( "Result: {}", cfg );
		
		assertThat ( cfg.getName () ).as ( "name" ).isEqualTo ( "The Super Cool App" );
		assertThat ( cfg.getVersion () ).as ( "version" ).isEqualTo ( 2.5 );
		
		var expectedOpts = Set.of ( "default options", "advanced options", "looking-for-trouble options" );
		assertThat ( cfg.getOptions () )
			.as ( "options" )
			.containsExactlyInAnyOrderElementsOf ( expectedOpts );
	}
	
	/**
	 * {@link ObjectMapper} throws errors if a YAML field can't be mapped to the target POJO.
	 * TODO: should we more liberal, via {@link DeserializationFeature#FAIL_ON_UNKNOWN_PROPERTIES}?
	 */
	@Test
	public void testMappingWithUnusedFields ()
	{
		assertThatExceptionOfType ( UnrecognizedPropertyException.class )
			.as ( "Exception for a non-mapped field" )
			.isThrownBy ( () -> 
				YAMLLoader.loadYAMLFromFile ( TEST_DATA_DIR + "mapping-unused-fields.yml", TestTarget.class )
			);
	}
	
	/**
	 * You can leverage {@link StandardEnvironment Spring interpolation} to solve expressions like 
	 * <tt>${propName}</tt>. The names are resolved from Java properties or enviornment variables. 
	 */
	@Test
	public void testInterpolation ()
	{
		// Properties can come from either the Java properties (-D) or the environment.
		var testName = System.getenv ( "yamlUtils_testName" );
		var sysp = System.getProperties ();
		var optionsName = "options";
		
		sysp.setProperty ( "testPrefix", "interpolation" );
		sysp.setProperty ( "optionsName", optionsName );

		TestTarget cfg = YAMLLoader.loadYAMLFromFile ( TEST_DATA_DIR + "interpolation.yml", TestTarget.class );

		log.info ( "Result: {}", cfg );
		
		assertThat ( cfg.getName () ).as ( "name" ).isEqualTo ( format ( "The %s App", testName ) );
		assertThat ( cfg.getVersion () ).as ( "version" ).isEqualTo ( 2.5d );
		
		var expectedOpts = Set.of ( "default " + optionsName, "advanced " + optionsName );
		assertThat ( cfg.getOptions () )
			.as ( "options" )
			.containsExactlyInAnyOrderElementsOf ( expectedOpts );
	}

	/**
	 * This is an example of {@link YAMLLoader#MERGE_SUFFIX merge option} applied to nested objects and 
	 * also applied to nested array fields.
	 * 
	 * See the test files nested-mapping.yml.
	 */
	@Test
	public void testNestedMapping ()
	{
		TestTarget cfg = YAMLLoader.loadYAMLFromFile ( TEST_DATA_DIR + "nested-mapping.yml", TestTarget.class );
		log.info ( "Result: {}", cfg );
		assertThat ( cfg.getName () ).as ( "name" ).isEqualTo ( "The Super Cool App" );
		assertThat ( cfg.getVersion () ).as ( "version" ).isEqualTo ( 2.5d );
		
		TestTarget child = cfg.getChild ();
		assertThat ( child ).as ( "child" ).isNotNull ();
		assertThat ( child.getName () ).as ( "child.name" ).isEqualTo ( "The Child App" );
		assertThat ( child.getVersion () ).as ( "child.version" ).isEqualTo ( 6.0 );
	
		var expectedOpts = Set.of ( "default child options", "advanced child options" );
		assertThat ( child.getOptions () )
			.as ( "child.options" )
			.containsExactlyInAnyOrderElementsOf ( expectedOpts );
	}
	
	/**
	 * You can use the {@link YAMLLoader#PROPDEF_FIELD} field to define variables. See the custom-prop.yml
	 * example.
	 */
	@Test
	public void testCustomProperties ()
	{
		// Properties can come from either the Java properties (-D) or the environment.
		var testName = System.getenv ( "yamlUtils_testName" );
		
		TestTarget cfg = YAMLLoader.loadYAMLFromFile ( TEST_DATA_DIR + "custom-props.yml", TestTarget.class );

		log.info ( "Result: {}", cfg );
		
		assertThat ( cfg.getName () ).as ( "name" ).isEqualTo ( format ( "The %s App", testName ) );
		assertThat ( cfg.getVersion () ).as ( "version" ).isEqualTo ( 2.5d );
		
		assertThat ( cfg.getOptions () )
			.as ( "options" )
			.containsExactly ( "default options" );
	}

	/**
	 * Variables are inherited by included files, but not vice versa, see the example.
	 */
	@Test
	public void testCustomPropertiesInclusions ()
	{		
		TestTarget cfg = YAMLLoader.loadYAMLFromFile ( TEST_DATA_DIR + "custom-props-inclusions.yml", TestTarget.class );

		log.info ( "Result: {}", cfg );
		
		// The localVar placeholder are left unchanged, cause it's defined in the included file only
		assertThat ( cfg.getName () ).as ( "name" ).isEqualTo ( "The Nice App ${localVar}" );
		
		// This is re-defined in the included file, but the upper level wins
		assertThat ( cfg.getVersion () ).as ( "version" ).isEqualTo ( 2.0d );
		
		// This is composed by a mix of upper-level and local variables/values. The value is added to the
		// top-level object, since the including file doesn't mention it.
		assertThat ( cfg.getDescription () )
			.as ( "description" )
			.isEqualTo ( "The Nice App: Description from the included file. Default version: 1.0" );
	}
	
	/**
	 * You can use certain default properties for interpolation, see {@link YAMLLoader}.
	 */
	@Test
	public void testDefaultProps ()
	{
		var cfgName = "default-props.yml";
		var includedName = "default-props-1.yml";
		
		TestTarget cfg = YAMLLoader.loadYAMLFromFile ( TEST_DATA_DIR + cfgName, TestTarget.class );
		
		var expectedOpts = Set.of (
			"Top file is " + Path.of ( TEST_DATA_DIR, cfgName ).toAbsolutePath ().toString (),
			"Top dir is " + Path.of ( TEST_DATA_DIR ).toAbsolutePath ().toString (),
			"Included file is " + Path.of ( TEST_DATA_DIR, "subdir", includedName ).toAbsolutePath ().toString (),
			"Included dir is " + Path.of ( TEST_DATA_DIR, "subdir" ).toAbsolutePath ().toString ()
		);
		assertThat ( cfg.getOptions () )
			.as ( "options" )
			.containsExactlyInAnyOrderElementsOf ( expectedOpts );
	}
	
	/**
	 * the {@link YAMLLoader#INCLUDES_OPTIONAL_FIELD} can be used to have optional inclusions, ie, included files which are
	 * actually loaded if they exists.
	 * 
	 * In particular, this can be useful to define files that contain an optional inclusion like
	 * config-local.yml. A file like this can be auto-updated without loosing the specific user-provided
	 * configuration for an app.
	 * 
	 */
	@Test
	public void testOptionalInclusion ()
	{
		TestTarget cfg = YAMLLoader.loadYAMLFromFile ( TEST_DATA_DIR + "optional-inclusion.yml", TestTarget.class );
		log.info ( "Result: {}", cfg );
		assertThat ( cfg.getName () ).as ( "name" ).isEqualTo ( "The Super Cool App" );
		assertThat ( cfg.getVersion () ).as ( "version" ).isEqualTo ( 2.5d );
		
		TestTarget child = cfg.getChild ();
		assertThat ( child ).as ( "child" ).isNotNull ();
		assertThat ( child.getName () ).as ( "child.name" ).isEqualTo ( "The Child App" );
		assertThat ( child.getVersion () ).as ( "child.version" ).isEqualTo ( 6.0 );
	
		var expectedOpts = Set.of ( "default child options", "advanced child options" );
		assertThat ( child.getOptions () )
			.as ( "child.options" )
			.containsExactlyInAnyOrderElementsOf ( expectedOpts );
	}
	
}
