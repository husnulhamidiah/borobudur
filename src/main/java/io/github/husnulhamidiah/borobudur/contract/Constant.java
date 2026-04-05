package io.github.husnulhamidiah.borobudur.contract;

import clojure.lang.Keyword;

public class Constant {
    public static final Keyword SUCCESS = Keyword.intern("success");
    public static final Keyword SKIP = Keyword.intern("skip");
    public static final Keyword RETRY = Keyword.intern("retry");

    public static final Keyword START_FN = Keyword.intern("start-fn");
    public static final Keyword STOP_FN = Keyword.intern("stop-fn");
    public static final Keyword HANDLER_FN = Keyword.intern("handler-fn");
    public static final Keyword STREAM_ROUTES = Keyword.intern("stream-routes");
    public static final Keyword DEFAULT = Keyword.intern("default");
}

