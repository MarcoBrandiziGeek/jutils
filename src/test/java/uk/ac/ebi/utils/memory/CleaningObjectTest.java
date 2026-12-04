package uk.ac.ebi.utils.memory;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

/**
 *
 * @author brandizi
 * <dl><dt>Date:</dt><dd>31 Mar 2020</dd></dl>
 *
 */
public class CleaningObjectTest
{
	private Logger log = LogManager.getLogger ( this.getClass () );
	
	private class SelfDisposingObject extends CleaningObject
	{
		@Override
		public void close ()
		{
			log.info ( "close() invoked for {}!", this.getClass ().getSimpleName () );
			System.err.println ( "close() invoked for " + this.getClass ().getSimpleName () + "!" );
		}
		
		public void doSomething ()
		{
			log.info ( "Doing something, just to avoid code analysis warnings" );
		}
	}
	
	@Test @Disabled ( "To be completed" )
	public void testBasics ()
	{
		@SuppressWarnings ( { "resource" } )
		SelfDisposingObject obj = new SelfDisposingObject ();
		// TODO: we need something to trigger the disposal, for the moment we just check 
		// the logging output.
		obj.doSomething ();
	}
}
