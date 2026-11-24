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
package com.helger.genetic.tsp;

import java.text.NumberFormat;
import java.util.Locale;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.CheckForSigned;
import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.base.CGlobal;
import com.helger.base.debug.GlobalDebug;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.numeric.MathHelper;
import com.helger.base.timing.StopWatch;
import com.helger.genetic.GeneticAlgorithmRunner;
import com.helger.genetic.continuation.ContinuationInfinite;
import com.helger.genetic.continuation.ContinuationKnownOptimum;
import com.helger.genetic.continuation.ContinuationTimeBased;
import com.helger.genetic.continuation.IContinuation;
import com.helger.genetic.crossover.CrossoverOnePointInt;
import com.helger.genetic.crossover.CrossoverPartiallyMapped;
import com.helger.genetic.crossover.ICrossover;
import com.helger.genetic.decisionmaker.AbstractDecisionMakerRandom;
import com.helger.genetic.decisionmaker.DecisionMakerPercentage;
import com.helger.genetic.decisionmaker.DecisionMakerPercentageDecreasing;
import com.helger.genetic.eventhandler.EventHandlerCollecting;
import com.helger.genetic.eventhandler.IEventHandler;
import com.helger.genetic.model.chromosome.IChromosome;
import com.helger.genetic.mutation.IMutation;
import com.helger.genetic.mutation.MutationRandomMoveMultiple;
import com.helger.genetic.populationcreator.IPopulationCreator;
import com.helger.genetic.selector.ISelector;
import com.helger.genetic.selector.SelectorAllSortedBest;
import com.helger.genetic.selector.SelectorAlternating;
import com.helger.genetic.selector.SelectorTournament;
import com.helger.genetic.tsp.eventhandler.TSPEventHandlerLogging;
import com.helger.genetic.tsp.model.TSPChromosomeValidator;
import com.helger.genetic.tsp.model.TSPFitnessFunction;
import com.helger.genetic.tsp.mutation.TSPMutationGreedy;
import com.helger.genetic.tsp.populationcreator.TSPPopulationCreatorRandom;
import com.helger.matrix.Matrix;
import com.helger.text.locale.LocaleCache;

public class TSPRunner
{
  private static final Logger LOGGER = LoggerFactory.getLogger (TSPRunner.class);
  private static final Locale LOCALE = LocaleCache.getInstance ().getLocale ("de", "AT");

  private final String m_sID;

  private static String _asPerc (final int n1, final int n2)
  {
    return _asPerc (MathHelper.getDividedDouble (n1, n2));
  }

  /**
   * @param d
   *        A value between 0 and 1
   * @return The percentage string
   */
  @NonNull
  private static String _asPerc (final double d)
  {
    final NumberFormat aNF = NumberFormat.getPercentInstance (LOCALE);
    aNF.setMaximumFractionDigits (2);
    return aNF.format (d);
  }

  public TSPRunner (@NonNull @Nonempty final String sID)
  {
    ValueEnforcer.notEmpty (sID, "ID");
    m_sID = sID;
  }

  @NonNull
  public IChromosome runWithDefaultSettings (@NonNull final Matrix aDistances,
                                             @Nonnegative final double dOptimumDistance)
  {
    final int nCities = aDistances.getRowDimension ();

    // Build input parameters
    final TSPFitnessFunction ff = new TSPFitnessFunction (aDistances);
    final TSPChromosomeValidator cv = true ? null : new TSPChromosomeValidator (nCities);

    // Limit population size, to city size
    final int nPopulationSize = Math.min (nCities, 32);

    final IEventHandler eh = false ? new EventHandlerCollecting () : new TSPEventHandlerLogging ();
    IContinuation aNestedCont = null;
    if (dOptimumDistance >= 0)
    {
      // Handle known optimum
      aNestedCont = new ContinuationKnownOptimum (ff.getFitness (dOptimumDistance), eh, aNestedCont);
    }
    if (true)
      aNestedCont = new ContinuationTimeBased (20 * CGlobal.MILLISECONDS_PER_SECOND, aNestedCont);
    final IContinuation cont = new ContinuationInfinite (aNestedCont);
    final IPopulationCreator pc = new TSPPopulationCreatorRandom (nCities, nPopulationSize, ff, cv);
    final ISelector s = true ? new SelectorAllSortedBest (2)
                             : new SelectorAlternating (new SelectorAllSortedBest (4),
                                                        new SelectorTournament (),
                                                        10000,
                                                        eh)
                             {
                               @Override
                               protected void onCrossoverSelectionAlternation (@SuppressWarnings ("unused") @NonNull final ISelector aNewCS)
                               {
                                 if (GlobalDebug.isDebugMode ())
                                   LOGGER.info ("Switching crossover selector to " + aNewCS.getClass ().getName ());
                               }
                             };
    final DecisionMakerPercentage cdm = true ? new DecisionMakerPercentage (2)
                                             : new DecisionMakerPercentageDecreasing (12, 0.5, 1, 5000)
                                             {
                                               @Override
                                               protected void onPercentageChange ()
                                               {
                                                 if (false)
                                                   LOGGER.info ("New cdm% of " + _asPerc (getPercentage () / 100));
                                               }
                                             };
    final ICrossover c = true ? new CrossoverPartiallyMapped (cdm) : new CrossoverOnePointInt (cdm);
    final AbstractDecisionMakerRandom mdm = false ? new DecisionMakerPercentage (75)
                                                  : new DecisionMakerPercentageDecreasing (50, 2, 1, 5000)
                                                  {
                                                    @Override
                                                    protected void onPercentageChange ()
                                                    {
                                                      if (false)
                                                        LOGGER.info ("New mdm% of " +
                                                                        _asPerc (getPercentage () / 100));
                                                    }
                                                  };
    final IMutation m = true ? new TSPMutationGreedy (mdm, aDistances) : new MutationRandomMoveMultiple (mdm);
    return run (aDistances, dOptimumDistance, ff, eh, cont, pc, s, c, m);
  }

  /**
   * Run the TSP with the given matrix
   *
   * @param aDistances
   *        Symmetric distance matrix
   * @param dOptimumDistance
   *        The optimum, known length. May be -1 to indicate unknown.
   * @param ff
   *        fitness function
   * @param aEventHandler
   *        event handler
   * @param aContinuation
   *        continuation condition
   * @param aPopulationCreator
   *        population creator
   * @param aSelector
   *        chromosome selector
   * @param aCrossover
   *        crossover algorithm
   * @param aMutation
   *        mutation algorithm
   * @return Best matching {@link IChromosome}
   */
  @NonNull
  public IChromosome run (@NonNull final Matrix aDistances,
                          @CheckForSigned final double dOptimumDistance,
                          @NonNull final TSPFitnessFunction ff,
                          @NonNull final IEventHandler aEventHandler,
                          @NonNull final IContinuation aContinuation,
                          @NonNull final IPopulationCreator aPopulationCreator,
                          @NonNull final ISelector aSelector,
                          @NonNull final ICrossover aCrossover,
                          @NonNull final IMutation aMutation)
  {
    if (aDistances == null)
      throw new NullPointerException ("distances");
    if (aDistances.getRowDimension () != aDistances.getColumnDimension ())
      throw new IllegalArgumentException ("Passed Matrix is not symmetrical!");

    final NumberFormat aNF = NumberFormat.getInstance (LOCALE);
    aNF.setMaximumFractionDigits (2);

    final int nCities = aDistances.getRowDimension ();

    if (GlobalDebug.isDebugMode ())
      LOGGER.info ("Trying to solve TSP '" +
                      m_sID +
                      "' with " +
                      aNF.format (nCities) +
                      " cities" +
                      (dOptimumDistance >= 0 ? " with known optimum of " + aNF.format (dOptimumDistance) : ""));

    // Solve TSP
    final StopWatch aSW = StopWatch.createdStarted ();
    final IChromosome aBest = new GeneticAlgorithmRunner (aEventHandler,
                                                          aContinuation,
                                                          aPopulationCreator,
                                                          aSelector,
                                                          aCrossover,
                                                          aMutation).run ();
    aSW.stop ();

    // Show results
    final double dBestFoundDistance = ff.getDistance (aBest);
    String sComparedToOpt = "";
    if (dOptimumDistance >= 0)
      sComparedToOpt = " (" + _asPerc (dBestFoundDistance / dOptimumDistance) + " of optimum)";

    if (GlobalDebug.isDebugMode ())
      LOGGER.info ("Shortest path has length " +
                      aNF.format (dBestFoundDistance) +
                      sComparedToOpt +
                      " after " +
                      aNF.format (aEventHandler.getLastGeneration ()) +
                      " generations (in " +
                      aSW.getMillis () +
                      "ms which is =" +
                      aNF.format ((double) aEventHandler.getLastGeneration () /
                                  aSW.getMillis () *
                                  CGlobal.MILLISECONDS_PER_SECOND) +
                      " generations per second)");
    if (GlobalDebug.isDebugMode ())
      LOGGER.info ("Crossovers executed: " +
                      aNF.format (aCrossover.getExecutionCount ()) +
                      " out of " +
                      aNF.format (aCrossover.getTryCount ()) +
                      " = " +
                      _asPerc (aCrossover.getExecutionCount (), aCrossover.getTryCount ()));
    if (GlobalDebug.isDebugMode ())
      LOGGER.info ("Mutations executed: " +
                      aNF.format (aMutation.getExecutionCount ()) +
                      " out of " +
                      aNF.format (aMutation.getTryCount ()) +
                      " = " +
                      _asPerc (aMutation.getExecutionCount (), aMutation.getTryCount ()));
    return aBest;
  }
}
