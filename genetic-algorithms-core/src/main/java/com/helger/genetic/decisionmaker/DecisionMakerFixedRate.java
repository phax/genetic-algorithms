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
package com.helger.genetic.decisionmaker;

import com.helger.annotation.Nonnegative;
import com.helger.base.enforce.ValueEnforcer;

/**
 * Do it every n of m calls (modulo).
 *
 * @author Philip Helger
 */
public class DecisionMakerFixedRate implements IDecisionMaker
{
  private final int m_nEvery;
  private final int m_nOf;
  private int m_nCall = 0;

  /**
   * Constructor. With parameters (1, 3) it should be done at the 1st, 4th, 7th
   * etc. call. With parameters (1, 4) it should be done at the 1st, 5th, 9th
   * etc. call. With parameters (2, 4) it should be done at the 2nd, 6th, 10th
   * etc. call.
   *
   * @param nEvery
   *        The index for which sthg. should be done
   * @param nOf
   *        The round to be done
   */
  public DecisionMakerFixedRate (@Nonnegative final int nEvery, @Nonnegative final int nOf)
  {
    ValueEnforcer.isGT0 (nEvery, "Every");
    ValueEnforcer.isGT0 (nOf, "Of");
    ValueEnforcer.isTrue (nEvery <= nOf, "every must be <= than of");
    // -1 because of modulo to work correctly
    m_nEvery = nEvery - 1;
    m_nOf = nOf;
  }

  public boolean shouldDoIt ()
  {
    final boolean bShouldDoIt = (m_nCall % m_nOf) == m_nEvery;
    m_nCall++;
    return bShouldDoIt;
  }
}
