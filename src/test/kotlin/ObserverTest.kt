import observer.AbstractSubject
import observer.Observer
import kotlin.test.Test
import kotlin.test.assertEquals

/** A minimal concrete [AbstractSubject] for exercising the base implementation directly. */
private class TestSubject<T> : AbstractSubject<T>()

class ObserverTest {

    @Test
    fun `a subscribed observer receives every notified value, in order`() {
        val subject = TestSubject<Int>()
        val received = mutableListOf<Int>()
        subject.subscribe(Observer { received.add(it) })

        subject.notifyObservers(1)
        subject.notifyObservers(2)
        subject.notifyObservers(3)

        assertEquals(listOf(1, 2, 3), received)
    }

    @Test
    fun `multiple observers on the same subject all receive the same value`() {
        val subject = TestSubject<String>()
        val a = mutableListOf<String>()
        val b = mutableListOf<String>()
        subject.subscribe(Observer { a.add(it) })
        subject.subscribe(Observer { b.add(it) })

        subject.notifyObservers("hello")

        assertEquals(listOf("hello"), a)
        assertEquals(listOf("hello"), b)
    }

    @Test
    fun `an unsubscribed observer stops receiving values`() {
        val subject = TestSubject<Int>()
        val received = mutableListOf<Int>()
        val observer = Observer<Int> { received.add(it) }
        subject.subscribe(observer)

        subject.notifyObservers(1)
        subject.unsubscribe(observer)
        subject.notifyObservers(2)

        assertEquals(listOf(1), received)
    }

    @Test
    fun `subscribing the same observer instance twice does not double-notify it`() {
        val subject = TestSubject<Int>()
        val received = mutableListOf<Int>()
        val observer = Observer<Int> { received.add(it) }

        subject.subscribe(observer)
        subject.subscribe(observer)
        subject.notifyObservers(1)

        assertEquals(listOf(1), received)
    }

    @Test
    fun `unsubscribing an observer that was never subscribed is a harmless no-op`() {
        val subject = TestSubject<Int>()
        // Should not throw.
        subject.unsubscribe(Observer { })
        subject.notifyObservers(1)
    }

    @Test
    fun `an observer that unsubscribes itself mid-notification does not affect the current dispatch`() {
        val subject = TestSubject<Int>()
        val received = mutableListOf<Int>()
        lateinit var selfUnsubscribing: Observer<Int>
        selfUnsubscribing = Observer { value ->
            received.add(value)
            subject.unsubscribe(selfUnsubscribing)
        }
        subject.subscribe(selfUnsubscribing)

        subject.notifyObservers(1) // fires once, unsubscribing itself during the callback
        subject.notifyObservers(2) // should no longer be notified

        assertEquals(listOf(1), received)
    }
}
