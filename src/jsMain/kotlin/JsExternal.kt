@file:Suppress("UNCHECKED_CAST")

import FakeSync.promise
import kotlin.js.Promise
import kotlin.js.unsafeCast

@JsModule("localforage")
@JsNonModule
external object LocalForage {
    fun setItem(key: String, value: Any): Promise<*>
    fun getItem(key: String): Promise<Any?>
    fun removeItem(key: String): Promise<Any?>
    fun keys(): Promise<Any?>
    fun config(config: LocalForageConfig)
}

data class LocalForageConfig(val name: String)

suspend fun <T> getForage(key: String): T? {
    return promise {
        LocalForage.getItem(key) as Promise<T?>
    }
}

suspend fun getForageKeys(): List<String> {
    return promise {
        LocalForage.keys().unsafeCast<Promise<Array<String>>>()
    }!!.toList()
}

suspend fun setForage(key: String, value: Any) {
    promise {
        LocalForage.setItem(key, value)
    }
}

suspend fun setForages(keysToValues: Map<String, String?>) {
    promise {
        Promise.all(keysToValues.map { (key, value) ->
            if (value != null) {
                LocalForage.setItem(key, value)
            } else {
                LocalForage.removeItem(key)
            }
        }.toTypedArray())
    }
}


@JsModule("mermaid")
@JsNonModule
external object Mermaid {
    @JsName("default")
    val api: MermaidApi
}

external interface MermaidApi {
    fun initialize(config: dynamic)
    fun render(id: String, source: String): Promise<RenderedMermaid>
}

external interface RenderedMermaid {
    val svg: String
}

fun initMermaid() {
    Mermaid.api.initialize(js("({ startOnLoad: false })"))
}