import {
  useEffect,
  useState,
} from 'react';

import {
  generatePostvisitSummary,
  getPostvisitSummary,
  savePrescription,
  getDoctorPrescription,
} from '../services/api';

function PostVisit({
  appointment,
  onBack,
}) {

  const [notes, setNotes] = useState(
    appointment.doctorNotes || ''
  );

  const [prescription, setPrescription] =
    useState('');

  const [result, setResult] =
    useState(null);

  const [loading, setLoading] =
    useState(false);

  const [loadingExisting, setLoadingExisting] =
    useState(true);

  const [error, setError] =
    useState('');

  /*
   * Load saved prescription and AI summary
   * whenever the Post-Visit page opens.
   *
   * This is what makes the data survive
   * a browser refresh.
   */
  useEffect(() => {

    async function loadExistingData() {

      try {

        setLoadingExisting(true);
        setError('');

        /*
         * Load prescription.
         *
         * This endpoint is specifically for
         * the doctor.
         */
        try {

          const prescriptionData =
              await getDoctorPrescription(
                appointment.id
              );

          if (
            prescriptionData &&
            prescriptionData.prescriptionText
          ) {

            setPrescription(
              prescriptionData.prescriptionText
            );

          }

        } catch (prescriptionError) {

          /*
           * No prescription yet is normal.
           *
           * Do not show an error when the
           * prescription simply doesn't exist.
           */

        }

        /*
         * Load AI post-visit summary.
         */
        try {

          const summaryData =
              await getPostvisitSummary(
                appointment.id
              );

          if (
            summaryData &&
            summaryData.generationStatus ===
              'SUCCESS'
          ) {

            setResult(
              summaryData
            );

          }

        } catch (summaryError) {

          /*
           * No summary yet is also normal.
           */

        }

      } finally {

        setLoadingExisting(false);

      }
    }

    loadExistingData();

  }, [appointment.id]);

  async function handleGenerate() {

    if (!notes.trim()) {

      setError(
        'Please enter clinical notes.'
      );

      return;
    }

    if (!prescription.trim()) {

      setError(
        'Please enter the prescription.'
      );

      return;
    }

    try {

      setLoading(true);
      setError('');

      /*
       * Save:
       *
       * 1. Prescription
       * 2. Clinical notes
       *
       * The backend saves both in one
       * transactional service operation.
       */
      await savePrescription(
        appointment.id,
        prescription,
        notes
      );

      /*
       * Generate AI summary.
       */
      const data =
        await generatePostvisitSummary(
          appointment.id,
          notes,
          prescription
        );

      if (
        data.generationStatus ===
        'FAILED'
      ) {

        setError(
          data.errorMessage ||
          'Failed to generate the patient-friendly summary.'
        );

        return;
      }

      setResult(data);

    } catch (error) {

      setError(
        error.message ||
        'Something went wrong.'
      );

    } finally {

      setLoading(false);

    }
  }

  return (
    <main className="appointments-page">

      <button
        type="button"
        className="back-button"
        onClick={onBack}
      >
        ← Back
      </button>

      <section className="appointments-card">

        <div className="appointments-header">

          <h1>
            Post-Visit
          </h1>

          <p>
            Complete the patient's visit and
            generate a patient-friendly summary.
          </p>

        </div>

        <div className="appointment-detail">

          <strong>
            Appointment
          </strong>

          <p>
            {appointment.startTime
              ? new Date(
                  appointment.startTime
                ).toLocaleString()
              : 'Appointment'}
          </p>

        </div>

        {appointment.chiefComplaint && (

          <div className="appointment-detail">

            <strong>
              Chief Complaint
            </strong>

            <p>
              {appointment.chiefComplaint}
            </p>

          </div>

        )}

        {appointment.patientNotes && (

          <div className="appointment-detail">

            <strong>
              Patient Notes
            </strong>

            <p>
              {appointment.patientNotes}
            </p>

          </div>

        )}

        <label>
          Clinical Notes
        </label>

        <textarea
          rows="7"
          value={notes}
          onChange={(e) =>
            setNotes(e.target.value)
          }
          placeholder="Enter clinical notes..."
        />

        <label>
          Prescription
        </label>

        <textarea
          rows="7"
          value={prescription}
          onChange={(e) =>
            setPrescription(
              e.target.value
            )
          }
          placeholder={
            "Medicine: Paracetamol\n" +
            "Dosage: 500mg\n" +
            "Frequency: Twice daily\n" +
            "Duration: 5 days"
          }
        />

        <div
          style={{
            marginTop: '8px',
            marginBottom: '16px',
          }}
        >

          <small>
            Prescription will be saved and
            made available to the patient.
          </small>

        </div>

        {error && (

          <p className="dashboard-error">
            {error}
          </p>

        )}

        <button
          type="button"
          onClick={handleGenerate}
          disabled={
            loading ||
            loadingExisting
          }
          className="view-doctor-button"
        >

          {loading
            ? 'Saving and generating...'
            : loadingExisting
              ? 'Loading...'
              : 'Save Prescription & Generate Summary'}

        </button>

        {result && (

          <section
            className="appointment-detail"
            style={{
              marginTop: '24px',
            }}
          >

            <h2>
              Patient-Friendly Summary
            </h2>

            {result.summary && (

              <p>
                {result.summary}
              </p>

            )}

            {result.followUpSteps &&
              Array.isArray(
                result.followUpSteps
              ) &&
              result.followUpSteps.length > 0 && (

                <>
                  <h3>
                    Follow-up Steps
                  </h3>

                  <ul>

                    {result.followUpSteps.map(
                      (step, index) => (

                        <li key={index}>
                          {step}
                        </li>

                      )
                    )}

                  </ul>
                </>

              )}

          </section>

        )}

      </section>

    </main>
  );
}

export default PostVisit;