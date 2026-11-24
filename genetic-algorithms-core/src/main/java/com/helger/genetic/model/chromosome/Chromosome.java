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
package com.helger.genetic.model.chromosome;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.equals.EqualsHelper;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.collection.CollectionHelper;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;
import com.helger.genetic.model.IFitnessFunction;
import com.helger.genetic.model.gene.GeneDouble;
import com.helger.genetic.model.gene.GeneInt;
import com.helger.genetic.model.gene.IGene;

/**
 * Default implementation of {@link IChromosome}.
 * 
 * @author Philip Helger
 */
public class Chromosome implements IChromosome
{
  private final IFitnessFunction m_aFitnessFunction;
  private final IChromsomeValidator m_aChromsomeValidator;
  private final ICommonsList <? extends IGene> m_aGenes;
  // Status cache
  private final int m_nGeneCount;
  private Double m_aFitness;

  public Chromosome (@NonNull final IChromosome aChromsome, @NonNull @Nonempty final IGene... aGenes)
  {
    this (aChromsome.getFitnessFunction (), aChromsome.getValidator (), aGenes);
  }

  public Chromosome (@NonNull final IFitnessFunction aFitnessFunction,
                     @Nullable final IChromsomeValidator aChromsomeValidator,
                     @NonNull @Nonempty final IGene... aGenes)
  {
    this (aFitnessFunction, aChromsomeValidator, new CommonsArrayList <> (aGenes));
  }

  public Chromosome (@NonNull final IChromosome aChromsome,
                     @NonNull @Nonempty final ICommonsList <? extends IGene> aGenes)
  {
    this (aChromsome.getFitnessFunction (), aChromsome.getValidator (), aGenes);
  }

  public Chromosome (@NonNull final IFitnessFunction aFitnessFunction,
                     @Nullable final IChromsomeValidator aChromsomeValidator,
                     @NonNull @Nonempty final ICommonsList <? extends IGene> aGenes)
  {
    if (aFitnessFunction == null)
      throw new NullPointerException ("fitnessFunction");
    if (CollectionHelper.isEmpty (aGenes))
      throw new IllegalArgumentException ("No genes provided!");
    m_aFitnessFunction = aFitnessFunction;
    m_aChromsomeValidator = aChromsomeValidator;
    m_aGenes = aGenes;
    m_nGeneCount = aGenes.size ();
  }

  @Nonnegative
  public int getGeneCount ()
  {
    return m_nGeneCount;
  }

  @NonNull
  public IGene getGene (@Nonnegative final int nIndex)
  {
    return m_aGenes.get (nIndex);
  }

  @NonNull
  @ReturnsMutableCopy
  public ICommonsList <IGene> getAllGenes ()
  {
    return new CommonsArrayList <> (m_aGenes);
  }

  @NonNull
  @ReturnsMutableCopy
  public IGene [] getGeneArray ()
  {
    return m_aGenes.toArray (new IGene [m_nGeneCount]);
  }

  @ReturnsMutableCopy
  public int @NonNull [] getGeneIntArray ()
  {
    final int nGenes = m_nGeneCount;
    final IGene [] aGenes = m_aGenes.toArray (new IGene [nGenes]);
    final int [] ret = new int [nGenes];
    for (int i = 0; i < nGenes; ++i)
      ret[i] = aGenes[i].intValue ();
    return ret;
  }

  @ReturnsMutableCopy
  public double @NonNull [] getGeneDoubleArray ()
  {
    final int nGenes = m_nGeneCount;
    final IGene [] aGenes = m_aGenes.toArray (new IGene [nGenes]);
    final double [] ret = new double [nGenes];
    for (int i = 0; i < nGenes; ++i)
      ret[i] = aGenes[i].doubleValue ();
    return ret;
  }

  @NonNull
  public IFitnessFunction getFitnessFunction ()
  {
    return m_aFitnessFunction;
  }

  @NonNull
  public Double getFitnessObj ()
  {
    // Lazy calculation with caching
    if (m_aFitness == null)
      m_aFitness = Double.valueOf (m_aFitnessFunction.getFitness (this));
    return m_aFitness;
  }

  public double getFitness ()
  {
    return getFitnessObj ().doubleValue ();
  }

  public boolean isFitterThan (@NonNull final IChromosome aChromosome)
  {
    return getFitnessObj ().compareTo (aChromosome.getFitnessObj ()) > 0;
  }

  @Nullable
  public IChromsomeValidator getValidator ()
  {
    return m_aChromsomeValidator;
  }

  public boolean isValid ()
  {
    return m_aChromsomeValidator == null || m_aChromsomeValidator.isValidChromosome (this);
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (!(o instanceof Chromosome))
      return false;
    final Chromosome rhs = (Chromosome) o;
    // fitness function and fitness are irrelevant
    return EqualsHelper.equals (m_aGenes, rhs.m_aGenes);
  }

  @Override
  public int hashCode ()
  {
    // fitness function and fitness are irrelevant
    return new HashCodeGenerator (this).append (m_aGenes).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("genes", m_aGenes).append ("fitness", m_aFitness).getToString ();
  }

  @NonNull
  public static Chromosome createGenesInt (@NonNull final IChromosome aChromosome,
                                           @Nonempty final int @NonNull... aGeneValues)
  {
    return createGenesInt (aChromosome.getFitnessFunction (), aChromosome.getValidator (), aGeneValues);
  }

  @NonNull
  public static Chromosome createGenesInt (@NonNull final IFitnessFunction aFitnessFunction,
                                           @Nullable final IChromsomeValidator aChromsomeValidator,
                                           @Nonempty final int @NonNull... aGeneValues)
  {
    final ICommonsList <GeneInt> aGenes = new CommonsArrayList <> (aGeneValues.length);
    for (final int nValue : aGeneValues)
      aGenes.add (new GeneInt (nValue));
    return new Chromosome (aFitnessFunction, aChromsomeValidator, aGenes);
  }

  @NonNull
  public static Chromosome createGenesDouble (@NonNull final IChromosome aChromosome,
                                              @Nonempty final double @NonNull... aGeneValues)
  {
    return createGenesDouble (aChromosome.getFitnessFunction (), aChromosome.getValidator (), aGeneValues);
  }

  @NonNull
  public static Chromosome createGenesDouble (@NonNull final IFitnessFunction aFitnessFunction,
                                              @Nullable final IChromsomeValidator aChromsomeValidator,
                                              @Nonempty final double @NonNull... aGeneValues)
  {
    final ICommonsList <GeneDouble> aGenes = new CommonsArrayList <> (aGeneValues.length);
    for (final double dValue : aGeneValues)
      aGenes.add (new GeneDouble (dValue));
    return new Chromosome (aFitnessFunction, aChromsomeValidator, aGenes);
  }
}
