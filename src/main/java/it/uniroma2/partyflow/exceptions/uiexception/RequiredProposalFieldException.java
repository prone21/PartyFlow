package it.uniroma2.partyflow.exceptions.uiexception;

import it.uniroma2.partyflow.enums.PROPOSAL_FIELDS;

public class RequiredProposalFieldException extends Exception {
    private final PROPOSAL_FIELDS proposalfield;

    public RequiredProposalFieldException(PROPOSAL_FIELDS proposalfield){
        super();
        this.proposalfield = proposalfield;
    }

    public PROPOSAL_FIELDS getField(){
        return this.proposalfield;
    }

}
