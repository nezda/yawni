/*
 *  Licensed to the Apache Software Foundation (ASF) under one or more
 *  contributor license agreements.  See the NOTICE file distributed with
 *  this work for additional information regarding copyright ownership.
 *  The ASF licenses this file to You under the Apache License, Version 2.0
 *  (the "License"); you may not use this file except in compliance with
 *  the License.  You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.yawni.wordnet;

import com.google.common.base.Joiner;
import com.google.common.base.Stopwatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;

import org.yawni.util.Utils;
import org.yawni.wordnet.WordNetInterface.WordNetVersion;

public class RelationTest {
  private static WordNetInterface WN;
  private static WordNetVersion VERSION;

  @BeforeClass
  public static void init() {
    WN = WordNet.getInstance();
    VERSION = WordNetVersion.detect();
  }

  @Test
  public void testAntonym() {
    System.err.println("testAntonym");
    // adj up#1 has ANTONYM adj down#1
    final Word upWord = WN.lookupWord("up", POS.ADJ);
    assertThat(upWord.getRelationTypes()).contains(RelationType.ANTONYM);
    final WordSense up1 = upWord.getSense(1);
    final Word downWord = WN.lookupWord("down", POS.ADJ);
    final WordSense down1 = downWord.getSense(1);
    assertThat(up1.getRelationTargets(RelationType.ANTONYM)).contains(down1);
    assertThat(down1.getRelationTargets(RelationType.ANTONYM)).contains(up1);

    // adj beutifulu#1 has ANTONYM adj ugly#1
    // https://sourceforge.net/tracker/index.php?func=detail&aid=1226746&group_id=33824&atid=409470
    final Word beautifulWord = WN.lookupWord("beautiful", POS.ADJ);
    assertThat(beautifulWord.getRelationTypes()).contains(RelationType.ANTONYM);
    final WordSense beautiful1 = beautifulWord.getSense(1);
    final Word uglyWord = WN.lookupWord("ugly", POS.ADJ);
    final WordSense ugly1 = uglyWord.getSense(1);
    assertThat(beautiful1.getRelationTargets(RelationType.ANTONYM)).contains(ugly1);
    assertThat(ugly1.getRelationTargets(RelationType.ANTONYM)).contains(beautiful1);
  }

  // test SEE_ALSO
  // ADJ"happy"#1 → {"cheerful", "contented", "content", "glad", "elated", "euphoric", "felicitous", "joyful", "joyous"}

  @Test
  public void testPertainym() {
    System.err.println("testPertainym");
    // adj presidential#1 has PERTAINYM noun president#3
    final Word presidentialWord = WN.lookupWord("presidential", POS.ADJ);
    assertThat(presidentialWord.getRelationTypes()).contains(RelationType.PERTAINYM);
    final WordSense presidential1 = presidentialWord.getSense(1);
    final Word presidentWord = WN.lookupWord("president", POS.NOUN);
    final WordSense president3 = presidentWord.getSense(3);
    assertThat(presidential1.getRelationTargets(RelationType.PERTAINYM)).contains(president3);
    // https://sourceforge.net/tracker/index.php?func=detail&aid=1372493&group_id=33824&atid=409470
    assertThat(presidential1.getRelationTargets(RelationType.DERIVED)).isEmpty();
  }

  @Test
  public void testDomainTypes() {
    System.err.println("testDomainTypes");
    // adj up#7 member of noun TOPIC computer#1
    final Word word = WN.lookupWord("up", POS.ADJ);
    System.err.println("word: "+word+" relationTypes: "+word.getRelationTypes());
    System.err.println("  "+word.getSense(7).getDescription());
    final RelationType[] relationTypes = new RelationType[] {
      //RelationType.DOMAIN,
      //RelationType.MEMBER_OF_TOPIC_DOMAIN,
      RelationType.DOMAIN_OF_TOPIC,
      //RelationType.MEMBER_OF_THIS_DOMAIN_TOPIC,
    };
    //FIXME assert something here, don't just print
    for (final RelationType relationType : relationTypes) {
      for (final RelationArgument target : word.getSense(7).getSynset().getRelationTargets(relationType)) {
        System.err.println(relationType + " target: " + target);
      }
    }
  }

  @Test
  public void testAttributeType() {
    System.err.println("testAttributeType");
    // adj low-pitch#1 is attribute of "pitch"#1
    final Word word = WN.lookupWord("low-pitched", POS.ADJ);
    System.err.println("word: "+word+" relationTypes: "+word.getRelationTypes());
    System.err.println("  "+word.getSense(1).getDescription());
    final RelationType[] relationTypes = new RelationType[] {
      RelationType.ATTRIBUTE,
    };
    //FIXME assert something here, don't just print
    for (final RelationType relationType : relationTypes) {
      for (final RelationArgument target : word.getSense(1).getSynset().getRelationTargets(relationType)) {
        System.err.println("  "+relationType+" target: "+target);
      }
    }
  }

  @Test
  public void testVerbFrames() {
    System.err.println("testVerbFrames");
    // verb "complete"#1 _synset_ has 4 generic verb frames
    // 1. Somebody ----s
    // 2. Somebody ----s something
    // 3. Something ----s something
    // 4. Somebody ----s VERB-ing
    // and 1 specific verb frame
    // 1. They won't %s the story
    // https://sourceforge.net/tracker/index.php?func=detail&aid=1749797&group_id=33824&atid=409471
    final Word complete = WN.lookupWord("complete", POS.VERB);
    final WordSense complete1 = complete.getSense(1);
    //TODO compare with wnb and what its actually supposed to do
    assertThat(complete1.getVerbFrames()).hasSize(5);
    final Word finish = WN.lookupWord("finish", POS.VERB);
    final WordSense finish1 = finish.getSense(1);
  }

  @Test
  public void testInstances() {
    System.err.println("testInstances");
    // noun "George Bush"#1 has
//    final Word georgeBush = WN.lookupWord("George Bush", POS.NOUN);
    final Word georgeBush = WN.lookupWord("Odessa", POS.NOUN);
    System.err.println("word: "+georgeBush+" relationTypes: "+georgeBush.getRelationTypes());
    System.err.println("  "+georgeBush.getSense(1).getDescription());
    final RelationType[] relationTypes = new RelationType[] {
      //FIXME make HYPONYM a superset of INSTANCE_HYPONYM ?
      RelationType.HYPONYM,
      RelationType.INSTANCE_HYPONYM,
      RelationType.HYPERNYM,
      RelationType.INSTANCE_HYPERNYM,
    };
    for (final RelationType relationType : relationTypes) {
      final List<RelationArgument> targets = georgeBush.getSense(1).getSynset().getRelationTargets(relationType);
      //assertTrue("type: "+relationType, targets.isEmpty() == false);
      // woah - WordSense targets are different than Synset targets ??
      // at a minimum this needs to be documented
      final List<RelationArgument> targetsAlt = georgeBush.getSense(1).getRelationTargets(relationType);
//      assertEquals("relationType: "+relationType, targets, targetsAlt);
      //assertTrue(targets == targetsAlt);
      for (final RelationArgument target : targets) {
        System.err.println("  " + relationType + " target: " + target);
      }
    }
  }

  @Test
  public void exhaustivelyTestRelations() {
    System.err.println("exhaustivelyTestRelations ["+WordNetVersion.detect()+"]");
    for (final RelationType relType : RelationType.values()) {
      int numLexical = 0, numSemantic = 0;
      for (final Relation rel : WN.relations(relType, POS.ALL)) {
        if (rel.isLexical()) {
          numLexical++;
        } else {
          numSemantic++;
        }
      }
      System.err.printf("  %-30s numLexical: %,12d numSemantic: %,12d\n", relType, numLexical, numSemantic);
    }
    // WordNet 3.0 outputs:
    //   hypernym @                     numLexical:            0 numSemantic:       97,666
    //   instance hypernym @i           numLexical:            0 numSemantic:        8,577
    //   hyponym ~                      numLexical:            0 numSemantic:       97,666
    //   instance hyponym ~i            numLexical:            0 numSemantic:        8,577
    //   derivationally related +       numLexical:       74,717 numSemantic:            0
    //   event +                        numLexical:       15,562 numSemantic:            0
    //   agent +                        numLexical:        5,902 numSemantic:            0
    //   result +                       numLexical:        2,710 numSemantic:            0
    //   by_means_of +                  numLexical:        2,407 numSemantic:            0
    //   undergoer +                    numLexical:        1,686 numSemantic:            0
    //   instrument +                   numLexical:        1,588 numSemantic:            0
    //   uses +                         numLexical:        1,440 numSemantic:            0
    //   state +                        numLexical:        1,012 numSemantic:            0
    //   property +                     numLexical:          628 numSemantic:            0
    //   location +                     numLexical:          532 numSemantic:            0
    //   material +                     numLexical:          226 numSemantic:            0
    //   vehicle +                      numLexical:          172 numSemantic:            0
    //   body_part +                    numLexical:           86 numSemantic:            0
    //   destination +                  numLexical:           34 numSemantic:            0
    //   attribute =                    numLexical:            0 numSemantic:        1,278
    // * also see ^                     numLexical:          580 numSemantic:        2,692
    //   entailment *                   numLexical:            0 numSemantic:          408
    //   cause >                        numLexical:            0 numSemantic:          220
    // * verb group $                   numLexical:            2 numSemantic:        1,748
    //   meronym %                      numLexical:            0 numSemantic:       22,187
    //   member meronym %m              numLexical:            0 numSemantic:       12,293
    //   substance meronym %s           numLexical:            0 numSemantic:          797
    //   part meronym %p                numLexical:            0 numSemantic:        9,097
    //   holonym #                      numLexical:            0 numSemantic:       22,187
    //   member holonym #m              numLexical:            0 numSemantic:       12,293
    //   substance holonym #s           numLexical:            0 numSemantic:          797
    //   part holonym #p                numLexical:            0 numSemantic:        9,097
    //   Domain Member -                numLexical:          435 numSemantic:        8,955
    // * Member of TOPIC domain -c      numLexical:           11 numSemantic:        6,643
    // * Member of USAGE domain -u      numLexical:          409 numSemantic:          967
    // * Member of REGION domain -r     numLexical:           15 numSemantic:        1,345
    //   similar to &                   numLexical:            0 numSemantic:       21,386
    //   participle of <                numLexical:           73 numSemantic:            0
    //   pertainym \                    numLexical:        4,801 numSemantic:            0
    //   derived from \                 numLexical:        3,222 numSemantic:            0
    //   antonym !                      numLexical:        7,979 numSemantic:            0
    //   Domain ;                       numLexical:          435 numSemantic:        8,955
    // * Domain of synset - TOPIC ;c    numLexical:           11 numSemantic:        6,643
    // * Domain of synset - USAGE ;u    numLexical:          409 numSemantic:          967
    // * Domain of synset - REGION ;r   numLexical:           15 numSemantic:        1,345
  }

  @Ignore
  @Test
  public void exhaustivelyTestVerbGroups() {
    System.err.println("exhaustivelyTestVerbGroups");
    int numLexical = 0, numSemantic = 0;
    for (final Relation vg : WN.relations(RelationType.VERB_GROUP, POS.VERB)) {
      if (vg.isLexical()) {
        System.err.println("  lexical VERB_GROUP: "+vg);
        numLexical++;
      } else {
        numSemantic++;
      }
    }
    // WordNet 3.0 outputs:
    //   [LexicalRelation VERB_GROUP from [WordSense 1432601@[POS verb]:"bear"#4] to [WordSense 1601234@[POS verb]:"bear"#12]]
    //   [LexicalRelation VERB_GROUP from [WordSense 1601234@[POS verb]:"bear"#12] to [WordSense 1432601@[POS verb]:"bear"#4]]
    //   numLexical: 2 numSemantic: 1,748
    System.err.printf("  numLexical: %,d numSemantic: %,d\n", numLexical, numSemantic);
  }

  @Test
  public void testVerbGroup2() {
    System.err.println("testVerbGroup2");
    // verb turn#1 groups with turn#4 and turn#19
    final Word turn = WN.lookupWord("turn", POS.VERB);
    final WordSense turn1 = turn.getSense(1);
    final WordSense turn4 = turn.getSense(4);
    final WordSense turn19 = turn.getSense(19);
    final List<Relation> turn1VGs = turn1.getSynset().getRelations(RelationType.VERB_GROUP);
    System.err.println("turn1VGs: "+turn1VGs);
    final List<RelationArgument> turn1VGTargets = turn1.getSynset().getRelationTargets(RelationType.VERB_GROUP);
    switch (VERSION) {
      case WN30:
        assertThat(turn1VGTargets).hasSize(2);
        assertThat(turn1VGTargets).containsAtLeast(turn4.getSynset(), turn19.getSynset());
      break;
    }

    // verb make#7 groups with make#43 and make#44
    final Word make = WN.lookupWord("make", POS.VERB);
    final WordSense make7 = make.getSense(7);
    final WordSense make43 = make.getSense(43);
    final WordSense make44 = make.getSense(44);
    final List<RelationArgument> make7VGs = make7.getSynset().getRelationTargets(RelationType.VERB_GROUP);
    switch (VERSION) {
      case WN30:
        assertThat(make7VGs).containsAtLeast(make43.getSynset(), make44.getSynset());
        break;
    }
  }

  @Ignore// re-writing
  @Test
  public void testVerbGroup() {
    System.err.println("testVerbGroup");
    // verb turn#1 groups with turn#4 and turn#19
    final Word word = WN.lookupWord("turn", POS.VERB);

    for (final WordSense sense : word) {
      final List<RelationArgument> g = new ArrayList<>();
      gather(sense.getSynset(), RelationType.VERB_GROUP, g);
      if (g.isEmpty()) {
        continue;
      }
      try {
        Collections.sort(g, new FocalWordSynsetComparator(word));
      } catch (IllegalArgumentException iae) {
        System.err.println("uh oh: "+iae);
      }
      System.err.println(sense+" VERB_GROUP:\n  "+Joiner.on("\n  ").join(g));
    }

    System.err.println(word);
    final WordSense s1 = word.getSense(1);
    System.err.println("  "+s1);
    RelationArgument syn1 = s1.getSynset();
    System.err.println("  "+syn1);
    // VERB_GROUP targets form a chain/tree: syn1 → {syn2}, syn2 → {syn3, syn4}, ...
    // To reveal the whole extent of the relation, the transitive closure implied by the explicit relations
    // must be expanded.  The result is fully connected groups (i.e., cliques) of related synsets.
    // This is not easily represented in our API without additional containers (e.g., List<List<Synset>>).

    // - gather these recursively
    final List<RelationArgument> g1 = new ArrayList<>();
    gather(syn1, RelationType.VERB_GROUP, g1);
//    System.err.println("g1: "+g1);
    System.err.println("g1:\n  "+Joiner.on("\n  ").join(g1));
    // most efficient way of enumerating verb groups:
    // - start with full set of Synset for given Word
    // - take 1st Synset,
    //   - follow VERB_GROUP pointers (? assert all targets in full set ?)
    //     - create Map<Synset, Set<Synset>> where value sets are shared

    // Oops! Only want results which stay within the Synsets *this* Word is in,
    // here we got derailed on VERB_GROUP path from work#26 → work#25
//  [WordSense 458471@[POS verb]:"turn"#25] VERB_GROUP:
//    [Synset 458754@[POS verb]<verb.change>{ferment#3, work#25}]
//    [Synset 458471@[POS verb]<verb.change>{sour#1, turn#25, ferment#4, work#26}]
  }

  private static class FocalWordSynsetComparator implements Comparator<RelationArgument> {
    private final Word focalWord;
    FocalWordSynsetComparator(final Word focalWord) {
      this.focalWord = focalWord;
    }
    @Override
    public int compare(RelationArgument s1, RelationArgument s2) {
      final WordSense ws1 = focalSense(s1.getSynset());
      final WordSense ws2 = focalSense(s2.getSynset());
      return Integer.signum(ws1.getSenseNumber() - ws2.getSenseNumber());
    }
    private WordSense focalSense(final Synset s) {
      final WordSense focalWordSense = s.getWordSense(focalWord);
      if (focalWordSense == null) {
        throw new IllegalArgumentException("Given "+s+" has no sense of focal Word "+focalWord);
      }
      return focalWordSense;
    }
  } // end class FocalWordSynsetComparator

  private static void gather(final RelationArgument source, final RelationType type, final List<RelationArgument> accum) {
//    for (final RelationArgument target : source.getRelationTargets(type)) {
    for (final Relation rel : source.getRelations(type)) {
      final RelationArgument target = rel.getTarget();
//      System.err.println("rel: "+rel);
      if (accum.contains(target)) {
        continue;
      }
      accum.add(target);
      gather(target, type, accum);
    }
  }

  @Test
  public void testLexicalRelations() {
    System.err.println("testLexicalRelations");
    final Set<RelationType> expectedLexicalRelations = EnumSet.noneOf(RelationType.class);
    for (final RelationType relType : RelationType.values()) {
      if (relType.isLexical()) {
        expectedLexicalRelations.add(relType);
      }
    }
    final Set<RelationType> foundLexicalRelations = EnumSet.noneOf(RelationType.class);
    for (final Synset synset : WN.synsets(POS.ALL)) {
      for (final Relation relation : synset.getRelations()) {
        if (relation.isLexical()) {
          foundLexicalRelations.add(relation.getType());
          if (relation.getType().isSemantic()) {
            //System.err.println("CONFUSED "+relation);
          }
        }
        // check if isLexical, relation source and target are WordSenses,
        // else both the source nor the target are Synsets
        if (relation.isLexical()) {
          assertThat(relation.getSource().getClass()).isEqualTo(WordSense.class);
          assertThat(relation.getTarget().getClass()).isEqualTo(WordSense.class);
//          assertThat(relation.getSource()).isInstanceOf(WordSense.class);
//          assertThat(relation.getTarget()).isInstanceOf(WordSense.class);
        } else {
          assertThat(relation.getSource().getClass()).isEqualTo(Synset.class);
          assertThat(relation.getTarget().getClass()).isEqualTo(Synset.class);
//          assertThat(relation.getSource()).isInstanceOf(Synset.class);
//          assertThat(relation.getTarget()).isInstanceOf(Synset.class);
        }
      }
      for (final LexicalRelation relation : synset.getLexicalRelations()) {
        assertThat(relation.isLexical()).isTrue();
      }
      for (final WordSense sense : synset) {
        for (final LexicalRelation relation : sense.getLexicalRelations()) {
          assertThat(relation.isLexical()).isTrue();
        }
      }
    }
    //System.err.printf("foundLexicalRelations.size(): %d expectedLexicalRelations.size(): %d\n",
    //  foundLexicalRelations.size(), expectedLexicalRelations.size());
    //System.err.printf("foundLexicalRelations: %s \nexpectedLexicalRelations: %s\n",
    //  foundLexicalRelations, expectedLexicalRelations);
    // compute the difference in these 2 sets:
    Set<RelationType> missing = EnumSet.copyOf(foundLexicalRelations);
    missing.removeAll(expectedLexicalRelations);
    //assertTrue(String.format("missing: %s\n", missing), missing.isEmpty());
    System.err.println("oddball semi-lexical RelationTypes: "+missing);
  }

  @Test
  public void testSemanticRelations() {
    System.err.println("testSemanticRelations");
    for (final Synset synset : WN.synsets(POS.ALL)) {
      for (final SemanticRelation relation : synset.getSemanticRelations(null)) {
        assertThat(relation.isSemantic()).isTrue();
        assertThat(relation.getType().isSemantic()).isTrue(); // msg: "! isSemantic(): "+relation
      }
      for (final WordSense sense : synset) {
        for (final SemanticRelation relation : sense.getSemanticRelations()) {
          assertThat(relation.isSemantic()).isTrue();
        }
      }
    }
  }

  @Test
  public void testAppliesTo() {
    assertThat(RelationType.INSTANCE_HYPERNYM.appliesTo(POS.NOUN)).isTrue();
    assertThat(RelationType.ENTAILMENT.appliesTo(POS.VERB)).isTrue();
    assertThat(RelationType.SIMILAR_TO.appliesTo(POS.ADJ)).isTrue();
    assertThat(RelationType.DERIVED.appliesTo(POS.ADV)).isTrue();
    assertThat(RelationType.INSTANCE_HYPERNYM.appliesTo(POS.VERB)).isFalse();
  }

  @Test(timeout = 30_000)
  public void testDistance() {
    final Synset tiger = WN.lookupWord("tiger", POS.NOUN).getSense(1).getSynset();
    final Synset parent = tiger.getSemanticRelationTargets(RelationType.HYPERNYM).findFirst().orElseThrow();
    final Synset grandparent = parent.getSemanticRelationTargets(RelationType.HYPERNYM).findFirst().orElseThrow();
    assertThat(Utils.distance(tiger, tiger)).isEqualTo(0);
    assertThat(Utils.distance(tiger, parent)).isEqualTo(1);
    assertThat(Utils.distance(tiger, grandparent)).isEqualTo(2);
    int i = 0;
    for (final Synset synset : WN.synsets(POS.NOUN)) {
      if (i++ % 1_000 == 0) {
        // value is incidental; the point is touching many distinct sources within the timeout
        assertWithMessage(synset.toString()).that(Utils.depth(synset)).isAtLeast(0);
      }
    }
  }

  @Test
  public void shortestPaths() {
    final Stopwatch stopwatch = Stopwatch.createStarted();
    final Synset tiger = WN.lookupWord("tiger", POS.NOUN).getSense(1).getSynset();
    final Synset king = WN.lookupWord("king", POS.NOUN).getSense(1).getSynset();
    final int actualTigerDepth = Utils.depth(tiger);
    final int actualKingDepth = Utils.depth(king);
    final Synset expectedLcs = WN.getSynsetAt(POS.NOUN, 7846).orElse(null);
    System.err.println("tiger: "+tiger+" depth: "+Utils.depth(tiger)); // depth: 4
    System.err.println("king: "+king+" depth: "+Utils.depth(king)); // depth: 6
    stopwatch.stop();
    System.err.println("lookups took: "+stopwatch);
    stopwatch.reset().start();
    final Synset actualLcs = Utils.getLeastCommonSubsumer(tiger, king);
    assertThat(actualTigerDepth).isEqualTo(4);
    assertThat(actualKingDepth).isEqualTo(6);
    assertWithMessage("actualLcs: "+actualLcs+" expectedLcs: "+expectedLcs).that(actualLcs.equals(expectedLcs)).isTrue();
    System.err.println("getLeastCommonSubsumer took: "+stopwatch);
  }
}