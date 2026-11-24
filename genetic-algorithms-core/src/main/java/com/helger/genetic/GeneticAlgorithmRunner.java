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
package com.helger.genetic;

import java.io.Serializable;

import org.jspecify.annotations.NonNull;

import com.helger.base.enforce.ValueEnforcer;
import com.helger.collection.commons.ICommonsList;
import com.helger.genetic.continuation.IContinuation;
import com.helger.genetic.crossover.ICrossover;
import com.helger.genetic.eventhandler.IEventHandler;
import com.helger.genetic.model.IMutablePopulation;
import com.helger.genetic.model.IPopulation;
import com.helger.genetic.model.chromosome.IChromosome;
import com.helger.genetic.mutation.IMutation;
import com.helger.genetic.populationcreator.IPopulationCreator;
import com.helger.genetic.selector.ISelector;

/**
 * <pre>
 *     [Start] Generate random population of n chromosomes (suitable solutions for the problem)
 *     [Fitness] Evaluate the fitness f(x) of each chromosome x in the population
 *     [New population] Create a new population by repeating following steps until the new population is complete
 *         [Selection] Select two parent chromosomes from a population
 *         [Crossover] With a crossover probability cross over the parents to form a new offspring (children). If no crossover was performed, offspring is an exact copy of parents.
 *         [Mutation] With a mutation probability mutate new offspring at each locus (position in chromosome).
 *         [Accepting] Place new offspring in a new population
 *     [Replace] Use new generated population for a further run of algorithm
 *     [Test] If the end condition is satisfied, stop, and return the best solution in current population
 *     [Loop] Go to step 2
 * </pre>
 *
 * @author Philip Helger
 */
public class GeneticAlgorithmRunner implements Serializable
{
  private final IEventHandler m_aEventHandler;
  private final IContinuation m_aContinuation;
  private final IPopulationCreator m_aPopulationCreator;
  private final ISelector m_aSelector;
  private final ICrossover m_aCrossover;
  private final IMutation m_aMutation;

  public GeneticAlgorithmRunner (@NonNull final IEventHandler aEventHandler,
                                 @NonNull final IContinuation aContinuation,
                                 @NonNull final IPopulationCreator aPopulationCreator,
                                 @NonNull final ISelector aSelector,
                                 @NonNull final ICrossover aCrossover,
                                 @NonNull final IMutation aMutation)
  {
    ValueEnforcer.notNull (aEventHandler, "EventHandler");
    ValueEnforcer.notNull (aContinuation, "Continuation");
    ValueEnforcer.notNull (aPopulationCreator, "PopulationCreator");
    ValueEnforcer.notNull (aSelector, "Selector");
    ValueEnforcer.notNull (aCrossover, "Crossover");
    ValueEnforcer.notNull (aMutation, "Mutation");

    m_aEventHandler = aEventHandler;
    m_aContinuation = aContinuation;
    m_aPopulationCreator = aPopulationCreator;
    m_aSelector = aSelector;
    m_aCrossover = aCrossover;
    m_aMutation = aMutation;
  }

  @NonNull
  public IChromosome run ()
  {
    // Invoke callback
    m_aContinuation.onStart ();

    // Start
    IPopulation aPrevPopulation = m_aPopulationCreator.createInitialPopulation ();

    // Check all created chromosomes for validity
    for (final IChromosome aChromosome : aPrevPopulation.getChromosomes ())
      if (!aChromosome.isValid ())
        throw new IllegalStateException ("Created illegal initial chromosome!");

    // Invoke event handler
    m_aEventHandler.onNewPopulation (aPrevPopulation);

    // Get fittest of initial population
    IChromosome aOverallBest = aPrevPopulation.getFittestChromosome ();

    // Invoke event handler
    m_aEventHandler.onNewFittestChromosome (aOverallBest);

    do
    {
      // Get all chromosomes from the previous population
      ICommonsList <IChromosome> aChromosomes = aPrevPopulation.getAllChromosomes ();

      // Selection and consistency checks
      aChromosomes = m_aSelector.selectSurvivingChromosomes (aChromosomes);

      // Crossover and consistency checks
      aChromosomes = m_aCrossover.crossover (aChromosomes);
      int nChromosomeIndex = 0;
      for (final IChromosome aChromosome : aChromosomes)
      {
        if (!aChromosome.isValid ())
          throw new IllegalStateException ("Crossover created illegal chromosome at index " +
                                           nChromosomeIndex +
                                           ": " +
                                           aChromosome);
        ++nChromosomeIndex;
      }

      // Mutation and consistency checks
      aChromosomes = m_aMutation.mutate (aChromosomes);
      int nMutationIndex = 0;
      for (final IChromosome aChromosome : aChromosomes)
      {
        if (!aChromosome.isValid ())
          throw new IllegalStateException ("Mutation created illegal chromosome at index " +
                                           nMutationIndex +
                                           ": " +
                                           aChromosome);
        ++nMutationIndex;
      }

      // Start building next population with the new chromosomes
      final IMutablePopulation aNextPopulation = m_aPopulationCreator.createEmptyPopulation ();
      aNextPopulation.addChromosomes (aChromosomes);

      // Invoke event handler
      m_aEventHandler.onNewPopulation (aNextPopulation);

      // Check fittest of newly created population
      final IChromosome aCurrentFittest = aNextPopulation.getFittestChromosome ();
      if (aCurrentFittest.isFitterThan (aOverallBest))
      {
        aOverallBest = aCurrentFittest;

        // Invoke event handler
        m_aEventHandler.onNewFittestChromosome (aCurrentFittest);
      }

      // Finally replace population
      aPrevPopulation = aNextPopulation;
    } while (m_aContinuation.shouldContinue (aPrevPopulation));

    // Finally
    return aOverallBest;
  }
}
