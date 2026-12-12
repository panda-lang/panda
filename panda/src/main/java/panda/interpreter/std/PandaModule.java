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

package panda.interpreter.std;

import panda.interpreter.architecture.module.Module;
import panda.interpreter.architecture.module.TypeLoader;
import panda.interpreter.architecture.packages.Package;
import panda.interpreter.architecture.type.Kind;
import panda.interpreter.architecture.type.PandaType;
import panda.interpreter.architecture.type.Reference;
import panda.interpreter.architecture.type.State;
import panda.interpreter.architecture.type.Type;
import panda.interpreter.architecture.type.Visibility;
import panda.interpreter.architecture.type.generator.TypeGenerator;
import panda.interpreter.architecture.type.member.method.PandaMethod;
import panda.interpreter.architecture.type.signature.GenericSignature;
import panda.interpreter.architecture.type.signature.Relation;
import panda.interpreter.architecture.type.signature.Signature;
import panda.interpreter.architecture.type.signature.TypedSignature;
import panda.interpreter.resource.Mappings;
import panda.interpreter.resource.Mappings.CustomInitializer;
import panda.interpreter.source.ClassSource;
import panda.interpreter.token.PandaSnippet;
import panda.std.Option;
import panda.std.reactive.Completable;

@Mappings(pkg = "panda", author = "panda", module = Package.DEFAULT_MODULE, commonPackage = "panda.std", classes = {
        "Array",
        "Pair",
        "Result"
})
public final class PandaModule implements CustomInitializer {

    @Override
    public void initialize(Module module, TypeGenerator typeGenerator, TypeLoader typeLoader) {
        Completable<Type> completableType = new Completable<>();
        ClassSource source = new ClassSource(module, Option.class);
        Reference reference = new Reference(completableType, module, "Option", Visibility.OPEN, Kind.TYPE, source.toLocation());
        GenericSignature generic = new GenericSignature(typeLoader, null, "T", null, new Signature[0], Relation.DIRECT, PandaSnippet.empty());

        Type type = PandaType.builder()
                .name(reference.getSimpleName())
                .module(module)
                .associatedType(Completable.completed(Option.class))
                .isNative(true)
                .signature(new TypedSignature(null, reference, new Signature[] { generic }, Relation.DIRECT, PandaSnippet.empty()))
                .location(reference.getLocation())
                .kind(Kind.of(Option.class))
                .state(State.of(Option.class))
                .visibility(Visibility.OPEN)
                .build();

        completableType.complete(typeGenerator.allocate(Option.class, type));
        module.add(reference);

        type.getMethods().declare("get", () -> PandaMethod.builder()
                .name("get")
                .type(type)
                .returnType(generic)
                .location(source.toLocation())
                .isNative(true)
                .customBody((method, stack, instance, arguments) -> ((Option<?>) instance).get())
                .build());

        typeLoader.load(type);
    }

}
