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
package com.helger.genetic.continuation;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonnegative;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.genetic.eventhandler.IEventHandler;
import com.helger.genetic.model.IPopulation;

/**
 * Continue up to a known optimum.
 *
 * @author Philip Helger
 */
public class ContinuationKnownOptimum extends AbstractContinuation
{
  private static final Logger LOGGER = LoggerFactory.getLogger (ContinuationKnownOptimum.class);

  private final double m_dOptimumFitness;
  private final IEventHandler m_aEventHandler;

  public ContinuationKnownOptimum (@Nonnegative final double dOptimumFitness,
                                   @NonNull final IEventHandler aEventHandler)
  {
    this (dOptimumFitness, aEventHandler, (IContinuation) null);
  }

  public ContinuationKnownOptimum (@Nonnegative final double dOptimumFitness,
                                   @NonNull final IEventHandler aEventHandler,
                                   @Nullable final IContinuation aNestedGACallback)
  {
    super (aNestedGACallback);
    ValueEnforcer.notNull (aEventHandler, "EventHandler");
    m_dOptimumFitness = dOptimumFitness;
    m_aEventHandler = aEventHandler;
  }

  @Override
  protected boolean internalShouldContinue (@NonNull final IPopulation aPopulation)
  {
    final double dKnownBestFitness = m_aEventHandler.getFittestChromosome ().getFitness ();
    final int nCmp = Double.compare (dKnownBestFitness, m_dOptimumFitness);
    if (nCmp == 0)
    {
      if (LOGGER.isDebugEnabled ())
        LOGGER.debug ("Found optimum fitness of " + dKnownBestFitness + "!");
    }
    else
      if (nCmp > 0)
      {
        LOGGER.warn ("Found something better than the optimum: " +
                     dKnownBestFitness +
                     " vs " +
                     m_dOptimumFitness +
                     "!!!");
      }
    return nCmp < 0;
  }
}
