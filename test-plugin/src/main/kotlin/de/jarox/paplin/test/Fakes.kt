package de.jarox.paplin.test

import java.lang.reflect.Proxy

/** An implementation of the interface [T] for tests, as no player joins the test server. */
inline fun <reified T : Any> fake(crossinline answer: (method: String, args: List<Any?>) -> Any?): T =
    Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { self, method, args ->
        when (method.name) {
            "hashCode" -> System.identityHashCode(self)
            "equals" -> self === args[0]
            "toString" -> "Fake ${T::class.java.simpleName}"
            else -> answer(method.name, args.orEmpty().toList())
        }
    } as T
