package io.github.husnulhamidiah.borobudur;

import clojure.java.api.Clojure;
import clojure.lang.IFn;
import clojure.lang.PersistentArrayMap;
import clojure.lang.PersistentHashMap;
import io.github.husnulhamidiah.borobudur.contract.Constant;

import java.util.HashMap;
import java.util.Map;

public class Borobudur {
    public static IFn Get() {
        // Initialize Clojure runtime
        Clojure.var("clojure.core", "require").invoke(Clojure.read("mount.core"));
        Clojure.var("clojure.core", "require").invoke(Clojure.read("ziggurat.init"));
        Clojure.var("clojure.core", "require").invoke(Clojure.read("ziggurat.config"));

        // Start ziggurat.config using mount
        IFn configFn = Clojure.var("ziggurat.config", "config");
        Clojure.var("mount.core", "start").invoke(configFn);

        return Clojure.var("ziggurat.init", "main");
    }

    public static void Run(IFn startFn, IFn stopFn, IFn handlerFn) {
        // Define stream-routes map
        Map<Object, Object> streamRoutes = new HashMap<>();
        streamRoutes.put(Constant.HANDLER_FN, handlerFn);

        Map<Object, Object> routesMap = new HashMap<>();
        routesMap.put(Constant.DEFAULT, PersistentArrayMap.create(streamRoutes));

        // Create a map containing start-fn, stop-fn, and stream-routes
        Map<Object, Object> zigguratArgs = new HashMap<>();
        zigguratArgs.put(Constant.START_FN, startFn);
        zigguratArgs.put(Constant.STOP_FN, stopFn);
        zigguratArgs.put(Constant.STREAM_ROUTES, PersistentArrayMap.create(routesMap));

        IFn zigguratMain = Get();
        zigguratMain.invoke(PersistentHashMap.create(zigguratArgs));
    }
}

