package edu.radford;

    /**
     * Printing for debuging. Contolled by a constant variable bellow.
     * 
     * @since 11-28-2026
     */
    public final class Debug{

        //change to true in order to print debugging info
        private static final boolean ENABLED = true;

        private Debug(){

        }

        /**
         * Prints a message only when debugging true
         * 
         * @param message the message to print
         */
        public static void println(Object message){
            if(ENABLED){
                System.out.println(message);
            }
        }

        /**
         * Prints an exception stack trace when debugging is enabled
         * 
         * @param e the exception to print
         */
        public static void error(Exception e){
            if(ENABLED){
                e.printStackTrace();
            }
        }
    }
