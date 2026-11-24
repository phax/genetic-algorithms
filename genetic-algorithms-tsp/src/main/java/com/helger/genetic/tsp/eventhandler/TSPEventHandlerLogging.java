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
package com.helger.genetic.tsp.eventhandler;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.genetic.eventhandler.EventHandlerCollecting;
import com.helger.genetic.eventhandler.IEventHandler;
import com.helger.genetic.model.IPopulation;
import com.helger.genetic.model.chromosome.IChromosome;
import com.helger.genetic.tsp.model.TSPFitnessFunction;

public class TSPEventHandlerLogging extends EventHandlerCollecting
{
  private static final Logger LOGGER = LoggerFactory.getLogger (TSPEventHandlerLogging.class);
  private final long m_nStartTime;

  public TSPEventHandlerLogging ()
  {
    this (null);
  }

  public TSPEventHandlerLogging (@Nullable final IEventHandler aNestedEventHandler)
  {
    super (aNestedEventHandler);
    m_nStartTime = System.currentTimeMillis ();
  }

  @Override
  protected void internalOnNewFittestChromosome (@NonNull final IChromosome aCurrentFittest)
  {
    final long nElaspedMS = System.currentTimeMillis () - m_nStartTime;
    final double dWorstCase = ((TSPFitnessFunction) aCurrentFittest.getFitnessFunction ()).getWorstCaseDistance ();
    LOGGER.info ("After " +
                    nElaspedMS +
                    " ms [Gen " +
                    getLastGeneration () +
                    "]: New shortest distance [" +
                    (dWorstCase - aCurrentFittest.getFitness ()) +
                    "]");
  }

  @Override
  protected void internalOnNewPopulation (@NonNull final IPopulation aPopulation)
  {
    if ((aPopulation.getGeneration () % 1000000) == 0)
    {
      final long nElaspedMS = System.currentTimeMillis () - m_nStartTime;
      LOGGER.info ("After " + nElaspedMS + "ms at generation " + aPopulation.getGeneration ());
    }
  }
}
