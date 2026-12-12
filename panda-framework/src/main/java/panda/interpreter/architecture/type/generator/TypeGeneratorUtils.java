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

import org.jetbrains.annotations.Nullable;
import panda.interpreter.architecture.module.Module;
import panda.interpreter.architecture.module.TypeLoader;
import panda.interpreter.architecture.type.Type;
import panda.interpreter.architecture.type.member.parameter.PropertyParameter;
import panda.interpreter.architecture.type.member.parameter.PropertyParameterImpl;
import panda.interpreter.architecture.type.signature.Signature;

import java.lang.reflect.Array;
import java.lang.reflect.Executable;
import java.lang.reflect.Parameter;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.List;

final class TypeGeneratorUtils {

    private TypeGeneratorUtils() { }

    static List<? extends PropertyParameter> toParameters(TypeGenerator typeGenerator, TypeLoader typeLoader, Type owner, Parameter[] parameters) {
        List<PropertyParameterImpl> mappedParameters = new ArrayList<>(parameters.length);

        for (int index = 0; index < parameters.length; index++) {
            Parameter parameter = parameters[index];
            Type type = typeLoader.load(typeGenerator.generate(typeLoader, owner.getModule(), parameter.getType().getSimpleName(), parameter.getType()).fetchType());
            Signature signature = resolveSignature(owner, parameter.getParameterizedType(), type);
            mappedParameters.add(new PropertyParameterImpl(index, signature, parameter.getName()));
        }

        return mappedParameters;
    }

    static Signature resolveSignature(Type owner, java.lang.reflect.Type declaredType, Type erasedType) {
        if (declaredType instanceof TypeVariable && ((TypeVariable<?>) declaredType).getGenericDeclaration() instanceof Class) {
            return owner.getSignature().findGeneric(declaredType.getTypeName())
                    .map(generic -> generic.getSecond())
                    .orElseGet(erasedType.getSignature());
        }

        return erasedType.getSignature();
    }

    static @Nullable Signature toVarArgsComponent(TypeGenerator typeGenerator, TypeLoader typeLoader, Module module, Executable executable) {
        if (!executable.isVarArgs()) {
            return null;
        }

        Class<?>[] parameterTypes = executable.getParameterTypes();
        Class<?> componentType = parameterTypes[parameterTypes.length - 1].getComponentType();
        return typeGenerator.findOrGenerate(typeLoader, module, componentType).getSignature();
    }

    static Object[] adaptArguments(Executable executable, Object[] arguments) {
        if (!executable.isVarArgs()) {
            return arguments;
        }

        Class<?>[] parameterTypes = executable.getParameterTypes();
        int varArgsIndex = parameterTypes.length - 1;

        if (arguments.length == parameterTypes.length && parameterTypes[varArgsIndex].isInstance(arguments[varArgsIndex])) {
            return arguments;
        }

        Object[] adaptedArguments = new Object[parameterTypes.length];
        System.arraycopy(arguments, 0, adaptedArguments, 0, varArgsIndex);

        Class<?> componentType = parameterTypes[varArgsIndex].getComponentType();
        Object varArgs = Array.newInstance(componentType, arguments.length - varArgsIndex);

        for (int index = varArgsIndex; index < arguments.length; index++) {
            Array.set(varArgs, index - varArgsIndex, arguments[index]);
        }

        adaptedArguments[varArgsIndex] = varArgs;
        return adaptedArguments;
    }

}
