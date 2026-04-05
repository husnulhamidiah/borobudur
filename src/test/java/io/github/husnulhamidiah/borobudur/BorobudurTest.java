package io.github.husnulhamidiah.borobudur;

import io.github.husnulhamidiah.borobudur.contract.Constant;
import clojure.lang.IFn;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Map;

class BorobudurTest {
    @Test
    void runBuildsExpectedArgsAndInvokesZigguratMain() {
        IFn startFn = Mockito.mock(IFn.class);
        IFn stopFn = Mockito.mock(IFn.class);
        IFn handlerFn = Mockito.mock(IFn.class);
        IFn zigguratMain = Mockito.mock(IFn.class);

        try (MockedStatic<Borobudur> borobudurStatic = Mockito.mockStatic(Borobudur.class, Mockito.CALLS_REAL_METHODS)) {
            borobudurStatic.when(Borobudur::Get).thenReturn(zigguratMain);

            Borobudur.Run(startFn, stopFn, handlerFn);
        }

        Mockito.verify(zigguratMain).invoke(Mockito.argThat(argument -> {
            if (!(argument instanceof Map<?, ?>)) {
                return false;
            }
            Map<?, ?> args = (Map<?, ?>) argument;

            if (args.get(Constant.START_FN) != startFn || args.get(Constant.STOP_FN) != stopFn) {
                return false;
            }

            Object streamRoutesObj = args.get(Constant.STREAM_ROUTES);
            if (!(streamRoutesObj instanceof Map<?, ?>)) {
                return false;
            }
            Map<?, ?> streamRoutes = (Map<?, ?>) streamRoutesObj;

            Object defaultRouteObj = streamRoutes.get(Constant.DEFAULT);
            if (!(defaultRouteObj instanceof Map<?, ?>)) {
                return false;
            }
            Map<?, ?> defaultRoute = (Map<?, ?>) defaultRouteObj;

            return defaultRoute.get(Constant.HANDLER_FN) == handlerFn;
        }));
    }
}

