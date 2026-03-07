package nu.keb.build.testsources.inheritance

sealed class Vehicle(val color: String) {
}

class Bike(color: String, val hasSupportWheels: Boolean) : Vehicle(color)

class Car(color: String, val horsePower: Int): Vehicle(color)
