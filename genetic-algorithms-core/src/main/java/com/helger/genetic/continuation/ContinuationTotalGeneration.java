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

import com.helger.annotation.Nonnegative;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.genetic.model.IPopulation;

/**
 * Continue for a total number of generations.
 * 
 * @author Philip Helger
 */
public class ContinuationTotalGeneration extends AbstractContinuation
{
  private final long m_nMaxGenerationCount;

  public ContinuationTotalGeneration (@Nonnegative final long nMaxGenerationCount)
  {
    this (nMaxGenerationCount, null);
  }

  public ContinuationTotalGeneration (@Nonnegative final long nMaxGenerationCount,
                                      @Nullable final IContinuation aNestedGACallback)
  {
    super (aNestedGACallback);
    ValueEnforcer.isGT0 (nMaxGenerationCount, "MaxGenerationCount");
    m_nMaxGenerationCount = nMaxGenerationCount;
  }

  public long getMaxGenerationCount ()
  {
    return m_nMaxGenerationCount;
  }

  @Override
  protected boolean internalShouldContinue (@NonNull final IPopulation aPopulation)
  {
    return aPopulation.getGeneration () < m_nMaxGenerationCount;
  }
}
