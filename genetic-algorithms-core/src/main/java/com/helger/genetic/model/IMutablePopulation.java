/**
 * Copyright (C) 2012-2019 Philip Helger
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.genetic.model;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonnegative;
import com.helger.genetic.model.chromosome.IChromosome;

/**
 * Mutable population interface.
 *
 * @author Philip Helger
 */
public interface IMutablePopulation extends IPopulation
{
  void addChromosome (@NonNull IChromosome aChromosome);

  void addChromosomes (@NonNull Iterable <? extends IChromosome> aChromosomes);

  void setChromosome (@Nonnegative int nIndex, @NonNull IChromosome aChromosome);

  void removeAllChromosomes ();
}
