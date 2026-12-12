/*
 * Copyright (c) 2021 dzikoysk
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package panda.interpreter.architecture.type.generator;

import panda.interpreter.architecture.module.TypeLoader;
import panda.interpreter.architecture.type.Type;
import panda.interpreter.architecture.type.member.MemberInvoker;
import panda.interpreter.architecture.type.member.method.PandaMethod;
import panda.interpreter.architecture.type.member.method.TypeMethod;
import panda.interpreter.architecture.type.member.parameter.PropertyParameter;
import panda.interpreter.architecture.type.signature.GenericSignature;
import panda.interpreter.architecture.type.signature.Relation;
import panda.interpreter.architecture.type.signature.Signature;
import panda.interpreter.architecture.type.signature.TypedSignature;
import panda.interpreter.runtime.PandaRuntimeException;
import panda.interpreter.token.PandaSnippet;
import panda.utilities.ClassUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.security.InvalidParameterException;
import java.util.List;

final class MethodGenerator {

    private final TypeGenerator generator;
    private final Type type;
    private final Method method;

    MethodGenerator(TypeGenerator generator, Type type, Method method) {
        if (method == null) {
            throw new InvalidParameterException("Method cannot be null");
        }

        this.generator = generator;
        this.type = type;
        this.method = method;
    }

    TypeMethod generate(TypeLoader typeLoader) {
        // TODO: Generate bytecode
        method.setAccessible(true);

        MemberInvoker<TypeMethod, Object, Object> methodBody = (typeMethod, stack, instance, arguments) -> {
            try {
                return method.invoke(instance, TypeGeneratorUtils.adaptArguments(method, arguments));
            } catch (InvocationTargetException invocationTargetException) {
                Throwable throwable = invocationTargetException.getTargetException();

                if (throwable instanceof Exception) {
                    throw (Exception) throwable;
                }

                throw new PandaRuntimeException("Internal error", throwable);
            } catch (IllegalArgumentException illegalArgumentException) {
                illegalArgumentException.printStackTrace();
                throw illegalArgumentException;
            }
        };

        List<? extends PropertyParameter> mappedParameters = TypeGeneratorUtils.toParameters(generator, typeLoader, type.getModule(), method.getParameters());

        Signature returnType = null;
        java.lang.reflect.Type genericReturnType = method.getGenericReturnType();

        if (genericReturnType instanceof ParameterizedType) {
            ParameterizedType parameterizedReturnType = (ParameterizedType) genericReturnType;
            Class<?> rawClass = ClassUtils.forName(parameterizedReturnType.getRawType().getTypeName()).get();
            Type rawType = typeLoader.forJavaType(rawClass).get();

            java.lang.reflect.Type[] actualTypeArguments = parameterizedReturnType.getActualTypeArguments();
            Signature[] signatures = new Signature[actualTypeArguments.length];

            for (int index = 0; index < actualTypeArguments.length; index++) {
                signatures[index] = new GenericSignature(typeLoader, null, actualTypeArguments[index].getTypeName(), null, new Signature[0], Relation.DIRECT, PandaSnippet.empty());
            }

            returnType = new TypedSignature(rawType.getSignature(), rawType.getReference(), signatures, Relation.DIRECT, PandaSnippet.empty());
        }

        if (returnType == null) {
            returnType = generator.findOrGenerate(typeLoader, type.getModule(), method.getReturnType()).getSignature();
        }

        return PandaMethod.builder()
                .name(method.getName())
                .type(type)
                .isNative(true)
                .isStatic(Modifier.isStatic(method.getModifiers()))
                .returnType(returnType)
                .location(type.getLocation())
                .customBody(methodBody)
                .parameters(mappedParameters)
                .varArgsComponent(TypeGeneratorUtils.toVarArgsComponent(generator, typeLoader, type.getModule(), method))
                .build();
    }

}
