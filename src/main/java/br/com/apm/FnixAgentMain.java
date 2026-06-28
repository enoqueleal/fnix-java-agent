package br.com.apm;

import br.com.apm.interceptor.TimeMeterInterceptor;
import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.implementation.MethodDelegation;
import net.bytebuddy.matcher.ElementMatchers;
import net.bytebuddy.utility.JavaModule;

import java.lang.instrument.Instrumentation;

public class FnixAgentMain {

    public static void premain(String agentArgs, Instrumentation inst) {

        System.out.println("[fnix agent] Agente Java iniciado com sucesso!");

        init(agentArgs, inst);

        System.out.println("[fnix agent] Agente instalado com sucesso! Aguardando carregamento de classes...");

    }

    public static void init(String agentArgs, Instrumentation inst) {

        new AgentBuilder.Default()
                .with(AgentBuilder.TypeStrategy.Default.REDEFINE)
                // Ignorar classes do JDK e bibliotecas, focar em classes da aplicação
                .ignore(ElementMatchers.nameStartsWith("java.")
                        .or(ElementMatchers.nameStartsWith("jdk."))
                        .or(ElementMatchers.nameStartsWith("sun."))
                        .or(ElementMatchers.nameStartsWith("javax."))
                        .or(ElementMatchers.nameStartsWith("jakarta."))
                        .or(ElementMatchers.nameStartsWith("org.springframework."))
                        .or(ElementMatchers.nameStartsWith("org.apache."))
                        .or(ElementMatchers.nameStartsWith("com.fasterxml."))
                        .or(ElementMatchers.nameStartsWith("io.micrometer."))
                        .or(ElementMatchers.nameStartsWith("io.github."))
                        .or(ElementMatchers.nameStartsWith("kong.unirest."))
                        .or(ElementMatchers.nameStartsWith("com.google."))
                        .or(ElementMatchers.nameStartsWith("net.bytebuddy.")))
                // Aceitar classes que terminam com Service
                .type(ElementMatchers.nameEndsWith("Service"))

                .transform((builder, typeDesc, classLoader, module, protectionDomain) -> {

                    System.out.println("[fnix agent] Transformando classe Service: " + typeDesc.getName());

                    return builder
                            .method(ElementMatchers.isPublic())
                            .intercept(MethodDelegation.to(TimeMeterInterceptor.class));
                })
                .with(new AgentBuilder.Listener() {

                    @Override
                    public void onDiscovery(String s, ClassLoader classLoader, JavaModule javaModule, boolean b) {
                        System.out.println("[fnix agent] Classe Service descoberta: " + s);
                    }

                    @Override
                    public void onTransformation(TypeDescription typeDesc, ClassLoader cl, JavaModule m, boolean loaded, net.bytebuddy.dynamic.DynamicType dt) {
                        System.out.println("[fnix agent] Classe transformada: " + typeDesc.getName());
                    }

                    @Override
                    public void onError(String typeName, ClassLoader cl, JavaModule m, boolean loaded, Throwable throwable) {
                        System.out.println("[fnix agent] Erro ao transformar " + typeName + ": " + throwable.getMessage());
                    }

                    @Override
                    public void onIgnored(TypeDescription typeDesc, ClassLoader cl, JavaModule m, boolean loaded) {
                        // Não logar classes ignoradas para reduzir ruído
                    }

                    @Override
                    public void onComplete(String typeName, ClassLoader cl, JavaModule m, boolean loaded) {
                    }
                }).installOn(inst);

    }

}
