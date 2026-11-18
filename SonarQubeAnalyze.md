# Impact Faible
* Remove redundant visibility modifiers from the methods of this test class. [java:S5786]
* Rename this bean to match the regular expression '^[a-z][a-zA-Z0-9]*$'. [java:S...]
* Add a private constructor to hide the implicit public one. [java:S1118]

# Impact Moyen
* Replace this persistent entity with a simple POJO or DTO object. [java:S4684]
* Replace this use of System.out by a logger. [java:S106]
* Remove this block of code, fill it in, or add a comment explaining why it is empty. [java:S108]
* Refactor the code of the lambda to have only one invocation possibly throwing a runtime exception. [java:S5778]
* Explicitly specify the time zone by passing a ZoneId or a Clock to the .now() method. [java:S...]

# Impact Important
* Revoke and change this secret, as it is compromised. [secrets:S...]
* Make sure this database password gets changed and removed from the code. [java:S2068]

