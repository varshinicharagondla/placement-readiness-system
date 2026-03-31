package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReadinessService {

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private DsaRepository dsaRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    public int calculateReadinessScore() {

        int skills = (int) skillRepository.count();
        int projects = (int) projectRepository.count();
        int dsa = (int) dsaRepository.count();

        StudentProfile profile = studentProfileRepository.findTopByOrderByIdDesc();

        double cgpa = 0;
        double attendance = 0;

        if (profile != null) {
            cgpa = profile.getCgpa();
            attendance = profile.getAttendance();
        }

        int score = 0;

        score += skills * 10;
        score += projects * 15;
        score += dsa * 10;
        score += (int) (cgpa * 10);
        score += (int) attendance;

        score = score / 5;

        return Math.min(score, 100);
    }

    public String checkEligibility(int score) {
        if (score >= 75) {
            return "Eligible for Placements";
        } else if (score >= 50) {
            return "Needs Improvement";
        } else {
            return "Not Ready for Placements";
        }
    }

    public String analyzeGaps(long skills, long projects, long dsa) {

        StringBuilder suggestion = new StringBuilder();

        if (skills < 3) {
            suggestion.append("Learn more technical skills. ");
        }

        if (projects < 2) {
            suggestion.append("Build more projects. ");
        }

        if (dsa < 5) {
            suggestion.append("Practice more DSA problems. ");
        }

        if (suggestion.length() == 0) {
            return "Great! You are on the right track.";
        }

        return suggestion.toString();
    }
}