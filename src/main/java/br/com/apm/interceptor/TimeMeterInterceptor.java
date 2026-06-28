package br.com.apm.interceptor;

import net.bytebuddy.implementation.bind.annotation.Origin;
import net.bytebuddy.implementation.bind.annotation.RuntimeType;
import net.bytebuddy.implementation.bind.annotation.SuperCall;

import java.lang.reflect.Method;
import java.util.concurrent.Callable;

public class TimeMeterInterceptor {

    @RuntimeType
    public static Object intercept(@Origin Method method, @SuperCall Callable<?> callable) throws Exception {

        long inicio = System.currentTimeMillis();

        try {

            return callable.call();

        } finally {

            long duracao = System.currentTimeMillis() - inicio;

            System.out.println("[fnix agent] " + method.getDeclaringClass().getSimpleName() + "." + method.getName() + "() levou " + duracao + "ms");

        }

    }

}
