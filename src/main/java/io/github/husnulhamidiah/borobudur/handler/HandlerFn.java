package io.github.husnulhamidiah.borobudur.handler;

import clojure.lang.AFunction;

public abstract class HandlerFn extends AFunction {
    public abstract Object invoke(Object payload);
}

