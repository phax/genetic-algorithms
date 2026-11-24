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
package com.helger.genetic.eventhandler;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.CheckForSigned;
import com.helger.annotation.style.OverrideOnDemand;
import com.helger.base.CGlobal;
import com.helger.genetic.model.IPopulation;
import com.helger.genetic.model.chromosome.IChromosome;

/**
 * Default implementation of {@link IEventHandler} that stores the event data
 * for later reuse.
 * 
 * @author Philip Helger
 */
public class EventHandlerCollecting implements IEventHandler
{
  private final IEventHandler m_aNestedEventHandler;
  private IPopulation m_aLastPopulation;
  private IChromosome m_aFittestChromosome;

  public EventHandlerCollecting ()
  {
    this ((IEventHandler) null);
  }

  public EventHandlerCollecting (@Nullable final IEventHandler aNestedEventHandler)
  {
    m_aNestedEventHandler = aNestedEventHandler;
  }

  /**
   * @param aPopulation
   *        The new population
   */
  @OverrideOnDemand
  protected void internalOnNewPopulation (@SuppressWarnings ("unused") @NonNull final IPopulation aPopulation)
  {}

  public final void onNewPopulation (@NonNull final IPopulation aPopulation)
  {
    m_aLastPopulation = aPopulation;
    internalOnNewPopulation (aPopulation);
    if (m_aNestedEventHandler != null)
      m_aNestedEventHandler.onNewPopulation (aPopulation);
  }

  @Nullable
  public final IPopulation getLastPopulation ()
  {
    return m_aLastPopulation;
  }

  @CheckForSigned
  public final long getLastGeneration ()
  {
    return m_aLastPopulation == null ? CGlobal.ILLEGAL_ULONG : m_aLastPopulation.getGeneration ();
  }

  /**
   * Called when a new overall fittest chromosome was detected
   *
   * @param aCurrentFittest
   *        The currently fittest chromosome. Never <code>null</code>.
   */
  @OverrideOnDemand
  protected void internalOnNewFittestChromosome (@SuppressWarnings ("unused") @NonNull final IChromosome aCurrentFittest)
  {}

  public final void onNewFittestChromosome (@NonNull final IChromosome aCurrentFittest)
  {
    m_aFittestChromosome = aCurrentFittest;
    internalOnNewFittestChromosome (aCurrentFittest);
    if (m_aNestedEventHandler != null)
      m_aNestedEventHandler.onNewFittestChromosome (aCurrentFittest);
  }

  @Nullable
  public final IChromosome getFittestChromosome ()
  {
    return m_aFittestChromosome;
  }
}
