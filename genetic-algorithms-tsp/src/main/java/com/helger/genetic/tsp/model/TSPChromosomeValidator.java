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
package com.helger.genetic.tsp.model;

import java.util.BitSet;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.genetic.model.chromosome.IChromosome;
import com.helger.genetic.model.chromosome.IChromsomeValidator;

@NotThreadSafe
public class TSPChromosomeValidator implements IChromsomeValidator
{
  private static final Logger LOGGER = LoggerFactory.getLogger (TSPChromosomeValidator.class);

  private final int m_nCities;
  private final BitSet m_aBits;

  public TSPChromosomeValidator (@Nonnegative final int nCities)
  {
    ValueEnforcer.isTrue (nCities >= 2, "City count must at least be 2!");
    m_nCities = nCities;
    m_aBits = new BitSet (nCities);
  }

  public boolean isValidChromosome (@NonNull final IChromosome aChromosome)
  {
    m_aBits.clear ();
    for (final int nCity : aChromosome.getGeneIntArray ())
      m_aBits.set (nCity);
    // If the next clear bit is the one "after" the last one, we're fine
    final int nMissingCity = m_aBits.nextClearBit (0);
    if (nMissingCity == m_nCities)
      return true;

    if (LOGGER.isWarnEnabled ())
      LOGGER.warn ("Chromosome misses gene " + nMissingCity + ": " + aChromosome.getAllGenes ());
    return false;
  }
}
