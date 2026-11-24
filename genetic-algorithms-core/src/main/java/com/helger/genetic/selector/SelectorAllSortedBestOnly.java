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
package com.helger.genetic.selector;

import org.jspecify.annotations.NonNull;

import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;
import com.helger.genetic.model.chromosome.IChromosome;

/**
 * Cross over selector:
 * <ul>
 * <li>Take all chromosomes in best fitting order</li>
 * <li>Always choose the best fitting chromosome</li>
 * </ul>
 *
 * @author Philip Helger
 */
public class SelectorAllSortedBestOnly extends AbstractSelector
{
  @NonNull
  public ICommonsList <IChromosome> selectSurvivingChromosomes (@NonNull final ICommonsList <IChromosome> aChromosomes)
  {
    // Sort all chromosomes by descending fitness
    final IChromosome aFittestChromosome = aChromosomes.getSortedInline (IChromosome.comparatorFitness ().reversed ())
                                                       .getFirstOrNull ();

    final int nChromosomes = aChromosomes.size ();
    final ICommonsList <IChromosome> ret = new CommonsArrayList <> ();
    for (int i = 0; i < nChromosomes; ++i)
      ret.add (aFittestChromosome);
    return ret;
  }
}
