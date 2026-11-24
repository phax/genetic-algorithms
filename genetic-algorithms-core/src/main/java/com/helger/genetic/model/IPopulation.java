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

import java.io.Serializable;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.annotation.style.ReturnsMutableObject;
import com.helger.collection.commons.ICommonsIterable;
import com.helger.collection.commons.ICommonsList;
import com.helger.genetic.model.chromosome.IChromosome;

/**
 * Read-only population interface.
 *
 * @author Philip Helger
 */
public interface IPopulation extends Serializable
{
  /**
   * @return The generation. The initial generation has value 0.
   */
  @Nonnegative
  long getGeneration ();

  @Nonnegative
  int getChromosomeCount ();

  @NonNull
  IChromosome getChromosome (@Nonnegative int nIndex);

  @NonNull
  @ReturnsMutableObject
  ICommonsIterable <IChromosome> getChromosomes ();

  @NonNull
  @ReturnsMutableObject
  ICommonsList <IChromosome> getAllChromosomes ();

  @NonNull
  @ReturnsMutableCopy
  IChromosome [] getChromosomeArray ();

  @NonNull
  IChromosome getFittestChromosome ();
}
