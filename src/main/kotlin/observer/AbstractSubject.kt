package observer

/**
 * Reusable base implementation of [Subject] — the heart of the Observer pattern. Every sensor
 * extends this class, so every sensor can be subscribed to. [subscribe] guards against adding the
 * same observer twice; [notifyObservers] delivers `value` to every currently-subscribed observer.
 */
abstract class AbstractSubject<T> : Subject<T> {

    private val observers: MutableList<Observer<T>> = mutableListOf()

    override fun subscribe(observer: Observer<T>) {
        if (observer !in observers) {
            observers.add(observer)
        }
    }

    override fun unsubscribe(observer: Observer<T>) {
        observers.remove(observer)
    }

    override fun notifyObservers(value: T) {
        // Notify a snapshot of the list, not the live list itself: if an observer's callback
        // subscribes or unsubscribes (e.g. a program tearing itself down mid-notification),
        // mutating `observers` while this loop iterates it would throw or skip entries.
        observers.toList().forEach { it.onUpdate(value) }
    }
}
