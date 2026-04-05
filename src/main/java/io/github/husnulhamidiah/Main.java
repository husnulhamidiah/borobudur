package io.github.husnulhamidiah;

import clojure.lang.IFn;
import io.github.husnulhamidiah.borobudur.Borobudur;
import io.github.husnulhamidiah.borobudur.contract.Constant;
import io.github.husnulhamidiah.borobudur.handler.HandlerFn;
import io.github.husnulhamidiah.borobudur.handler.StartFn;
import io.github.husnulhamidiah.borobudur.handler.StopFn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        // Define start-fn function
        IFn startFn = new StartFn() {
            @Override
            public Object invoke() {
                log.info("Starting borobudur");
                return null;
            }
        };

        // Define stop-fn function
        IFn stopFn = new StopFn() {
            @Override
            public Object invoke() {
                log.info("Stopping borobudur");
                return null;
            }
        };

        // Define handler-fn function
        IFn handlerFn = new HandlerFn() {
            @Override
            public Object invoke(Object payload) {
                log.info("Processing payload {}", payload);
                return Constant.SUCCESS;
            }
        };

        Borobudur.Run(startFn, stopFn, handlerFn);
    }
}
