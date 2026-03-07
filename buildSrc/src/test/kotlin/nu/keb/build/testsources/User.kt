package nu.keb.build.testsources

class User(var userName: String, var id: Int?, val age: Double, var items: List<String>)

class Users(val usersById: Map<String, User>)