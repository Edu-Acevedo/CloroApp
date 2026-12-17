package cl.duoc.clorocontrol.testing

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtensionContext
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/** Instala un Main dispatcher controlable para probar viewModelScope. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherExtension : BeforeEachCallback, AfterEachCallback {
    lateinit var dispatcher: TestDispatcher
        private set

    override fun beforeEach(context: ExtensionContext) {
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
    }

    override fun afterEach(context: ExtensionContext) {
        Dispatchers.resetMain()
    }
}
