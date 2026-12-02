package uk.ac.ebi.protvar.converter;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import uk.ac.ebi.protvar.model.data.GenomicScore;
import uk.ac.ebi.protvar.model.data.PangolinScore;
import uk.ac.ebi.protvar.model.response.Pangolin;
import uk.ac.ebi.protvar.model.data.GenomeToProteinMapping;
import uk.ac.ebi.protvar.model.response.Gene;
import uk.ac.ebi.protvar.model.score.Score;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class GeneConverter {
	private IsoformConverter isoformConverter;

	// Used in MixedInputMapper where ref-alt may be missing;
	// and we default to mappingRef and all alternative bases of that ref
	public List<Gene> createGenes(Set<String> altBases,
								List<GenomeToProteinMapping> mappings,
								List<GenomicScore> genomicScores,
								List<PangolinScore> pangolinScores,
								Map<String, List<Score>>  scoreMap) {
		if (mappings == null || mappings.isEmpty()) return Collections.emptyList();
		// Round B: return ALL overlapping genes (never drop a real mapping). Order so the gene carrying the
		// canonical (then MANE) leads; ensg breaks ties deterministically. (Was a dedup-to-one with a
		// nondeterministic HashMap fallback — canonical/MANE are now ordering signals, not a drop filter.)
		return mappings.stream()
				.collect(Collectors.groupingBy(GenomeToProteinMapping::getEnsg))
				.entrySet()
				.stream()
				.sorted(Comparator.comparingInt((Map.Entry<String, List<GenomeToProteinMapping>> e) -> geneRank(e.getValue()))
						.thenComparing(Map.Entry::getKey))
				.flatMap(entry -> {
					String ensg = entry.getKey();
					List<GenomeToProteinMapping> mappingList = entry.getValue();
					// gene-level fields come from the canonical (then MANE) row, not whichever row the DB returned first
					GenomeToProteinMapping representative = mappingList.stream()
							.min(Comparator.comparingInt(this::rowRank)
									.thenComparing(GenomeToProteinMapping::getAccession, Comparator.nullsLast(Comparator.naturalOrder())))
							.orElseThrow();

					return altBases.stream().map(altBase -> {
						var isoforms = isoformConverter.createIsoforms(altBase, mappingList, scoreMap);
						return Gene.builder()
								.ensg(ensg)
								.reverseStrand(representative.isReverseStrand())
								.geneName(representative.getGeneName())
								.refAllele(representative.getBaseNucleotide())
								.altAllele(altBase)
								.isoforms(isoforms)
								.caddScore(findScore(genomicScores, altBase, GenomicScore::getScore))
								.aviScore(findScore(genomicScores, altBase, GenomicScore::getAviScore))
								.pangolin(findPangolin(pangolinScores, altBase, ensg))
								.build();
					});
				})
				.collect(Collectors.toList());
	}

	private Double findScore(List<GenomicScore> scores, String altBase, Function<GenomicScore, Double> field) {
		return scores == null ? null :
				scores.stream()
						.filter(s -> altBase.equalsIgnoreCase(s.getAltAllele()))
						.map(field)
						.filter(Objects::nonNull)
						.findFirst()
						.orElse(null);
	}

	/** This gene's own Pangolin score (genes overlap, each has its own); none if Pangolin's ENSG differs from ours.
	 *  Pangolin's gene IDs are unversioned; ours carry the version (ENSG00000157404.18). */
	Pangolin findPangolin(List<PangolinScore> scores, String altBase, String ensg) {
		if (scores == null || ensg == null) return null;
		String gene = ensg.split("\\.")[0];
		return scores.stream()
						.filter(s -> altBase.equalsIgnoreCase(s.getAltAllele()) && gene.equals(s.getGeneId()))
						.findFirst()
						.map(Pangolin::of)
						.orElse(null);
	}

	/** Gene ordering rank (lower = earlier): canonical+MANE, then canonical, then MANE, then the rest. */
	private int geneRank(List<GenomeToProteinMapping> mappings) {
		if (hasCanonicalAndMane(mappings)) return 0;
		if (hasCanonical(mappings)) return 1;
		if (hasMane(mappings)) return 2;
		return 3;
	}

	private int rowRank(GenomeToProteinMapping m) {
		return m.isCanonical() ? (m.isManeSelect() ? 0 : 1) : (m.isManeSelect() ? 2 : 3);
	}

	private boolean hasCanonicalAndMane(List<GenomeToProteinMapping> mappings) {
		return mappings.stream().anyMatch(m -> m.isCanonical() && m.isManeSelect());
	}

	private boolean hasCanonical(List<GenomeToProteinMapping> mappings) {
		return mappings.stream().anyMatch(GenomeToProteinMapping::isCanonical);
	}

	private boolean hasMane(List<GenomeToProteinMapping> mappings) {
		return mappings.stream().anyMatch(GenomeToProteinMapping::isManeSelect);
	}

}
